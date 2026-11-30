package com.oreo.modulith.inventory.infra;

import com.oreo.modulith.inventory.infra.config.GuiRegistry;
import com.oreo.modulith.inventory.api.InventoryParameters;
import com.oreo.modulith.core.api.CoreConfigurationApi;
import com.oreo.modulith.inventory.application.InventoryService;
import dev.oreo.modulith.paper.PaperPlatform;
import com.oreo.modulith.inventory.infra.config.PatternRegistry;
import com.oreo.modulith.inventory.application.items.ItemLevelManager;
import com.oreo.modulith.inventory.infra.listeners.BottomInventoryListener;
import com.oreo.modulith.inventory.infra.listeners.ChatInputListener;
import com.oreo.modulith.inventory.infra.listeners.InputSlotListener;
import com.oreo.modulith.inventory.infra.listeners.PlayerDeathListener;
import com.oreo.modulith.inventory.infra.listeners.PlayerQuitListener;
import dev.oreo.modulith.core.ModuleContext;
import fr.minuskube.inv.InventoryManager;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

public final class InventoryResources {
    private InventoryResources() {}

    public static InventoryService start(InventoryParameters p, ModuleContext context, CoreConfigurationApi config) {
        var plugin = p.plugin();
        InventoryManager manager = new InventoryManager(plugin);
        p.inventory().accept(manager);
        manager.init();
        PatternRegistry patterns = new PatternRegistry(plugin);
        p.patterns().accept(patterns);
        patterns.reload();
        GuiRegistry registry = new GuiRegistry(plugin);
        p.registry().accept(registry);
        registry.reload();
        ItemLevelManager levels = new ItemLevelManager(plugin);
        p.levels().accept(levels);
        if (config.regenerateDefaultGuis())
            plugin.saveResource("item_upgrades/sword_upgrade.yml", true);
        levels.reload();
        context.services().publish(com.oreo.modulith.inventory.api.ItemLevelApi.class, levels);
        for (Listener listener : new Listener[] {new PlayerQuitListener(), new PlayerDeathListener(),
                new ChatInputListener(plugin), new BottomInventoryListener(plugin), new InputSlotListener(plugin), new InventoryCloseListener(plugin)}) {
            context.platform(PaperPlatform.class).registerListener(context, listener);
        }
        OptionalNpcListener.register(plugin, context, registry);
        return new InventoryService(plugin, registry);
    }

    public static void stop(InventoryParameters p) {
        InventoryShutdown.restorePlayers(p.plugin());
        p.service().accept(null);
        p.levels().accept(null);
        p.registry().accept(null);
        p.patterns().accept(null);
        p.inventory().accept(null);
        p.scripting().accept(null);
    }
}
