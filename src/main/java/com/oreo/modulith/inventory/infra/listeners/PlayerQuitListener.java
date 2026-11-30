package com.oreo.modulith.inventory.infra.listeners;

import com.oreo.modulith.inventory.api.sessions.ArgManager;
import com.oreo.modulith.inventory.api.sessions.ChatInputManager;
import com.oreo.modulith.inventory.infra.rendering.BottomInventoryService;
import com.oreo.modulith.inventory.infra.rendering.GuiInventoryProvider;
import com.oreo.modulith.inventory.api.sessions.NavigationManager;
import com.oreo.modulith.pagination.api.compat.PageManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

public class PlayerQuitListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        GuiInventoryProvider.clearPlayerCache(id);
        NavigationManager.clearAll(id);
        PageManager.clearPlayer(id);
        ArgManager.clear(id);
        ChatInputManager.remove(id);
        com.oreo.modulith.dialogs.infra.paper.PaperDialogSender.invalidateNative(id);

        if (BottomInventoryService.getInstance().isActive(id)) {
            
            BottomInventoryService.getInstance().clearSession(id);
        }
    }
}
