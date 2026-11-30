package com.oreo.modulith.commands.lifecycle;

import com.oreo.modulith.commands.infra.bukkit.SmartMenusCommand;
import com.oreo.modulith.commands.api.CommandRegistryApi;
import com.oreo.modulith.commands.api.CommandsParameters;
import com.oreo.modulith.commands.application.OreoReadyHandler;
import com.oreo.modulith.commands.infra.GuiCommandRegistry;
import com.oreo.modulith.integrations.api.IntegrationApi;
import com.oreo.modulith.inventory.api.InventoryApi;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;
import dev.oreo.modulith.paper.PaperPlatform;

@PluginModule("commands")
public final class CommandsModule implements MinecraftModule {
    private final CommandsParameters parameters;
    private final InventoryApi inventory;
    private final IntegrationApi integrations;
    public CommandsModule(CommandsParameters parameters, InventoryApi inventory, IntegrationApi integrations) {
        this.parameters = parameters;
        this.inventory = inventory;
        this.integrations = integrations;
    }
    @Override public void enable(ModuleContext context) {
        var plugin = parameters.plugin();
        CommandRegistryApi registry = new GuiCommandRegistry(plugin, inventory);
        context.lifecycle().onClose(parameters.stop());
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.lifecycle().onClose(registry::unregisterAll);
        context.services().publish(CommandRegistryApi.class, registry);
        parameters.bridge().accept(registry);
        var command = plugin.getCommand("smartmenus");
        if (command != null) {
            var executor = new SmartMenusCommand(plugin);
            context.lifecycle().onClose(() -> {
                command.setExecutor(null);
                command.setTabCompleter(null);
            });
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
        registry.registerAll();
        context.listen(new OreoReadyHandler(inventory, registry));
        parameters.start().run();
        context.platform(PaperPlatform.class).schedule(context, integrations::refreshOreoIfPresent);
    }
}
