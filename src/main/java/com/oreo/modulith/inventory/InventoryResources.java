package com.oreo.modulith.inventory;

import com.oreo.gui.GuiRegistry;
import com.oreo.gui.PatternRegistry;
import com.oreo.items.ItemLevelManager;
import com.oreo.listener.*;
import dev.oreo.modulith.core.ModuleContext;
import fr.minuskube.inv.InventoryManager;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

final class InventoryResources {
    private InventoryResources() {}

    static void start(InventoryParameters p, ModuleContext context) {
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
        if (plugin.getConfig().getBoolean("regenerate-default-guis", true))
            plugin.saveResource("item_upgrades/sword_upgrade.yml", true);
        levels.reload();
        for (Listener listener : new Listener[] {new PlayerQuitListener(), new PlayerDeathListener(),
                new ChatInputListener(plugin), new BottomInventoryListener(plugin), new InputSlotListener(plugin)}) {
            context.lifecycle().onClose(() -> HandlerList.unregisterAll(listener));
            plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        }
    }

    static void stop(InventoryParameters p) {
        InventoryShutdown.restorePlayers(p.plugin());
        p.levels().accept(null);
        p.registry().accept(null);
        p.patterns().accept(null);
        p.inventory().accept(null);
        p.scripting().accept(null);
    }
}
