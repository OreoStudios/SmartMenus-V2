package com.oreo;

import com.oreo.modulith.bedrock.application.forms.BedrockManager;
import com.oreo.modulith.dialogs.infra.paper.PaperDialogSender;
import com.oreo.modulith.dialogs.api.DialogParameters;
import com.oreo.modulith.dialogs.lifecycle.DialogsModule;
import com.oreo.modulith.animations.api.AnimationParameters;
import com.oreo.modulith.animations.lifecycle.AnimationsModule;
import com.oreo.modulith.pagination.api.PaginationParameters;
import com.oreo.modulith.pagination.lifecycle.PaginationModule;
import com.oreo.modulith.editor.lifecycle.EditorModule;
import com.oreo.modulith.editor.api.EditorParameters;
import com.oreo.modulith.core.lifecycle.CoreModule;
import com.oreo.modulith.core.api.CoreParameters;
import com.oreo.modulith.actions.lifecycle.ActionsModule;
import com.oreo.modulith.actions.api.ActionParameters;
import com.oreo.modulith.integrations.lifecycle.IntegrationsModule;
import com.oreo.modulith.integrations.api.IntegrationApi;
import com.oreo.modulith.integrations.api.IntegrationParameters;
import com.oreo.modulith.inventory.lifecycle.InventoryModule;
import com.oreo.modulith.inventory.api.InventoryApi;
import com.oreo.modulith.core.api.CoreConfigurationApi;
import com.oreo.modulith.inventory.api.InventoryParameters;
import com.oreo.modulith.packets.api.PacketRendererApi;
import com.oreo.modulith.packets.api.PacketParameters;
import com.oreo.modulith.packets.lifecycle.PacketEventsModule;
import com.oreo.modulith.storage.lifecycle.StorageModule;
import com.oreo.modulith.storage.api.StorageParameters;
import com.oreo.modulith.bedrock.lifecycle.BedrockModule;
import com.oreo.modulith.bedrock.api.BedrockParameters;
import com.oreo.modulith.converters.lifecycle.ConvertersModule;
import com.oreo.modulith.converters.api.ConversionParameters;
import com.oreo.modulith.converters.api.ConversionApi;
import com.oreo.modulith.commands.lifecycle.CommandsModule;
import com.oreo.modulith.commands.api.CommandsParameters;
import com.oreo.modulith.commands.api.CommandRegistryApi;
import com.oreo.modulith.scripting.lifecycle.ScriptingModule;
import com.oreo.modulith.scripting.api.ScriptingApi;
import com.oreo.modulith.scripting.api.ScriptingParameters;
import dev.oreo.modulith.paper.PaperModulith;
import com.oreo.modulith.editor.infra.bukkit.EditorManager;
import com.oreo.modulith.inventory.application.items.ItemLevelManager;
import com.oreo.modulith.inventory.infra.rendering.GuiInventoryProvider;
import com.oreo.modulith.inventory.infra.config.GuiRegistry;
import com.oreo.modulith.pagination.api.compat.PageManager;
import com.oreo.modulith.pagination.api.compat.DynamicSourceProvider;
import com.oreo.modulith.inventory.infra.config.PatternRegistry;
import com.oreo.modulith.integrations.infra.items.DefaultItemProvider;
import com.oreo.modulith.integrations.api.items.ItemProvider;
import com.oreo.modulith.scripting.api.compat.SmartMenusScriptEngine;
import com.oreo.modulith.core.api.util.MessageManager;
import fr.minuskube.inv.InventoryManager;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;
import org.bstats.charts.SingleLineChart;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class SmartMenus extends JavaPlugin {

    private PaperModulith modulith;
    private ConversionApi conversionApi;
    private InventoryApi inventoryApi;
    private IntegrationApi integrationApi;
    private InventoryManager inventoryManager;
    private GuiRegistry guiRegistry;
    private ItemProvider itemProvider;
    private MessageManager messageManager;
    private PatternRegistry patternRegistry;
    private SmartMenusScriptEngine scriptEngine;
    private EditorManager editorManager;
    private BedrockManager bedrockManager;
    private ItemLevelManager itemLevelManager;
    private com.oreo.modulith.storage.application.compat.CooldownManager cooldownManager;

    private CommandRegistryApi commandRegistry;

    @Override
    public void onEnable() {
        modulith = PaperModulith.builder(this)
                .functor(ScriptingModule.class, ScriptingParameters.defaults(this),
                        (parameters, context) -> new ScriptingModule(parameters))
                .functor(CoreModule.class, new CoreParameters(this, manager -> messageManager = manager),
                        (parameters, context) -> new CoreModule(parameters))
                .functor(StorageModule.class, new StorageParameters(this, manager -> cooldownManager = manager),
                        (parameters, context) -> new StorageModule(parameters))
                .functor(ConvertersModule.class, new ConversionParameters(getDataFolder().toPath(), service -> conversionApi = service),
                        (parameters, context) -> new ConvertersModule(parameters))
                .functor(EditorModule.class, new EditorParameters(this, manager -> editorManager = manager),
                        (parameters, context) -> new EditorModule(parameters))
                .functor(BedrockModule.class, new BedrockParameters(this, manager -> bedrockManager = manager),
                        (parameters, context) -> new BedrockModule(parameters))
                .functor(AnimationsModule.class, new AnimationParameters(GuiInventoryProvider::bindAnimationSessions),
                        (parameters, context) -> new AnimationsModule(parameters))
                .functor(PaginationModule.class, new PaginationParameters(PageManager::bind, DynamicSourceProvider::bind),
                        (parameters, context) -> new PaginationModule(parameters))
                .functor(ActionsModule.class, new ActionParameters(this),
                        (parameters, context) -> new ActionsModule(parameters))
                .functor(IntegrationsModule.class, new IntegrationParameters(this, service -> {
                            integrationApi = service;
                            itemProvider = service == null ? null : service.items();
                        }),
                        (parameters, context) -> new IntegrationsModule(parameters))
                .functor(PacketEventsModule.class, new PacketParameters(this),
                        (parameters, context) -> new PacketEventsModule(parameters))
                .functor(DialogsModule.class, new DialogParameters(PaperDialogSender::bindNativeSessions),
                        (parameters, context) -> new DialogsModule(parameters))
                .functor(InventoryModule.class, new InventoryParameters(this, manager -> inventoryManager = manager,
                                patterns -> patternRegistry = patterns, registry -> guiRegistry = registry,
                                levels -> itemLevelManager = levels, engine -> scriptEngine = engine,
                                service -> inventoryApi = service),
                        (parameters, context) -> new InventoryModule(parameters,
                                context.services().require(PacketRendererApi.class), context.services().require(ScriptingApi.class),
                                context.services().require(CoreConfigurationApi.class)))
                .functor(CommandsModule.class, new CommandsParameters(this, registry -> commandRegistry = registry, this::enableCommands, this::disableCommands),
                        (parameters, context) -> new CommandsModule(parameters,
                                context.services().require(InventoryApi.class), context.services().require(IntegrationApi.class)))
                .start();
    }

    private void enableCommands() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        int pluginId = 29355;
        Metrics metrics = new Metrics(this, pluginId);

        metrics.addCustomChart(new SingleLineChart("guis_loaded", () ->
                getGuiRegistry() != null ? getGuiRegistry().getGuiIds().size() : 0));

        metrics.addCustomChart(new SimplePie("hook_oreoessentials", () ->
                (getItemProvider() instanceof DefaultItemProvider dip && dip.hasOreoEconomy()) ? "yes" : "no"));

        printBanner();
        getLogger().info(messageManager.getMessage("loading.item_provider"));


        getLogger().info(messageManager.getMessage("loading.enabled"));
        getLogger().info(messageManager.getMessage("loading.oreo_currencies"));
        getLogger().info(messageManager.getMessage("loading.oreo_warps"));
        getLogger().info(messageManager.getMessage("loading.itemsadder"));
        getLogger().info(messageManager.getMessage("loading.nexo"));
        getLogger().info(messageManager.getMessage("loading.worldguard"));
        getLogger().info(messageManager.getMessage("loading.placeholderapi"));
        getLogger().info(messageManager.getMessage("loading.weather_world"));

        if (Bukkit.getPluginManager().getPlugin("ModeledNPCs") != null) {
            getLogger().info(messageManager.getMessage("loading.modelednpcs"));
        }

    }

    @Override
    public void onDisable() {
        if (modulith != null) {
            try {
                modulith.close();
            } finally {
                modulith = null;
            }
        }
    }

    private void disableCommands() {
        getLogger().info("Smart Menus disabled");
    }

    private void printBanner() {
        boolean peDetected = Bukkit.getPluginManager().getPlugin("packetevents") != null;
        String[] lines;
        if (peDetected) {
            lines = new String[]{
                " ",
                "  ┌──────────────────────────────────────────────────────────┐",
                "  │  ███████╗███╗   ███╗ █████╗ ██████╗ ████████╗           │",
                "  │  ██╔════╝████╗ ████║██╔══██╗██╔══██╗╚══██╔══╝           │",
                "  │  ███████╗██╔████╔██║███████║██████╔╝   ██║              │",
                "  │  ╚════██║██║╚██╔╝██║██╔══██║██╔══██╗   ██║              │",
                "  │  ███████║██║ ╚═╝ ██║██║  ██║██║  ██║   ██║              │",
                "  │  ╚══════╝╚═╝     ╚═╝╚═╝  ╚═╝╚═╝  ╚═╝   ╚═╝              │",
                "  │  ███╗   ███╗███████╗███╗   ██╗██╗   ██╗███████╗         │",
                "  │  ████╗ ████║██╔════╝████╗  ██║██║   ██║██╔════╝         │",
                "  │  ██╔████╔██║█████╗  ██╔██╗ ██║██║   ██║███████╗         │",
                "  │  ██║╚██╔╝██║██╔══╝  ██║╚██╗██║██║   ██║╚════██║         │",
                "  │  ██║ ╚═╝ ██║███████╗██║ ╚████║╚██████╔╝███████║         │",
                "  │  ╚═╝     ╚═╝╚══════╝╚═╝  ╚═══╝ ╚═════╝ ╚══════╝         │",
                "  │                                                          │",
                "  │   [+] PacketEvents DETECTED                              │",
                "  │       PACKET_EVENT bottom inventory mode available!      │",
                "  └──────────────────────────────────────────────────────────┘",
                " "
            };
        } else {
            lines = new String[]{
                " ",
                "  ┌──────────────────────────────────────────────────────────┐",
                "  │  ███████╗███╗   ███╗ █████╗ ██████╗ ████████╗           │",
                "  │  ██╔════╝████╗ ████║██╔══██╗██╔══██╗╚══██╔══╝           │",
                "  │  ███████╗██╔████╔██║███████║██████╔╝   ██║              │",
                "  │  ╚════██║██║╚██╔╝██║██╔══██║██╔══██╗   ██║              │",
                "  │  ███████║██║ ╚═╝ ██║██║  ██║██║  ██║   ██║              │",
                "  │  ╚══════╝╚═╝     ╚═╝╚═╝  ╚═╝╚═╝  ╚═╝   ╚═╝              │",
                "  │  ███╗   ███╗███████╗███╗   ██╗██╗   ██╗███████╗         │",
                "  │  ████╗ ████║██╔════╝████╗  ██║██║   ██║██╔════╝         │",
                "  │  ██╔████╔██║█████╗  ██╔██╗ ██║██║   ██║███████╗         │",
                "  │  ██║╚██╔╝██║██╔══╝  ██║╚██╗██║██║   ██║╚════██║         │",
                "  │  ██║ ╚═╝ ██║███████╗██║ ╚████║╚██████╔╝███████║         │",
                "  │  ╚═╝     ╚═╝╚══════╝╚═╝  ╚═══╝ ╚═════╝ ╚══════╝         │",
                "  │                                                          │",
                "  │   [-] PacketEvents NOT detected                          │",
                "  │       Only DEFAULT bottom inventory mode available.      │",
                "  └──────────────────────────────────────────────────────────┘",
                " "
            };
        }
        for (String line : lines) {
            getLogger().info(line);
        }
    }

    public ConversionApi getConversionApi() { return conversionApi; }
    public InventoryApi getInventoryApi() { return inventoryApi; }
    public com.oreo.modulith.integrations.api.EssentialsApi getEssentialsApi() {
        return integrationApi == null ? null : integrationApi.essentials();
    }
    public com.oreo.modulith.storage.api.CooldownGate getCooldownGate() { return cooldownManager; }
    public com.oreo.modulith.editor.api.EditorApi getEditorApi() { return editorManager; }
    public com.oreo.modulith.bedrock.api.BedrockApi getBedrockApi() { return bedrockManager; }
    public com.oreo.modulith.inventory.api.ItemLevelApi getItemLevelApi() { return itemLevelManager; }
    public ScriptingApi getScriptingApi() { return scriptEngine; }

    public InventoryManager getInventoryManager() {
        return inventoryManager;
    }

    public GuiRegistry getGuiRegistry() {
        return guiRegistry;
    }

    public ItemProvider getItemProvider() {
        return itemProvider;
    }

    public MessageManager getMessageManager() {
        return messageManager;
    }

    public PatternRegistry getPatternRegistry() {
        return patternRegistry;
    }

    public SmartMenusScriptEngine getScriptEngine() {
        return scriptEngine;
    }

    public EditorManager getEditorManager() { return editorManager; }
    public BedrockManager getBedrockManager() { return bedrockManager; }
    public ItemLevelManager getItemLevelManager() { return itemLevelManager; }
    public com.oreo.modulith.storage.application.compat.CooldownManager getCooldownManager() { return cooldownManager; }

    public void reloadGuis() {
        messageManager.reload();

        if (integrationApi != null) {
            integrationApi.reloadHooks();
        } else if (itemProvider instanceof DefaultItemProvider provider) {
            provider.reloadHooks();
        }

        patternRegistry.reload();

        if (commandRegistry != null) commandRegistry.unregisterAll();

        if (inventoryApi != null) inventoryApi.reload();
        else guiRegistry.reload();

        if (itemLevelManager != null) itemLevelManager.reload();

        if (commandRegistry != null) commandRegistry.registerAll();

        Map<String, String> replacements = new HashMap<>();
        replacements.put("count", String.valueOf(guiRegistry.getGuiIds().size()));
        getLogger().info(messageManager.getMessage("general.reload.success"));
        getLogger().info(messageManager.getMessage("general.reload.gui_count", replacements));
    }

}
