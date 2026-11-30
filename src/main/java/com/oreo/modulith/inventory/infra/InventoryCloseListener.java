package com.oreo.modulith.inventory.infra;

import com.oreo.SmartMenus;
import com.oreo.modulith.inventory.infra.rendering.GuiInventoryProvider;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;

public final class InventoryCloseListener implements Listener {
    private final SmartMenus plugin;
    public InventoryCloseListener(SmartMenus plugin) { this.plugin = plugin; }
    @EventHandler public void onClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player) GuiInventoryProvider.handleClose(plugin, player);
    }
}
