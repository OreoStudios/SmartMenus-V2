package com.oreo.modulith.inventory.infra;

import com.oreo.SmartMenus;
import com.oreo.modulith.inventory.api.sessions.ArgManager;
import com.oreo.modulith.inventory.api.sessions.ChatInputManager;
import com.oreo.modulith.inventory.api.sessions.NavigationManager;
import com.oreo.modulith.inventory.infra.rendering.BottomInventoryService;
import com.oreo.modulith.inventory.infra.rendering.GuiInventoryProvider;
import com.oreo.modulith.pagination.api.compat.PageManager;
import org.bukkit.entity.Player;
import java.util.UUID;
import java.util.logging.Level;

/** Restore real inventories before releasing session state, even if another player fails. */
final class InventoryShutdown {
    private InventoryShutdown() {}

    static void restorePlayers(SmartMenus plugin) {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            UUID id = player.getUniqueId();
            try {
                var bottom = BottomInventoryService.getInstance();
                if (bottom != null && bottom.isActive(id)) bottom.close(player);
            } catch (RuntimeException | LinkageError failure) {
                plugin.getLogger().log(Level.SEVERE, "Inventory restoration failed for " + id, failure);
            } finally {
                GuiInventoryProvider.clearPlayerCache(id);
                NavigationManager.clearAll(id);
                PageManager.clearPlayer(id);
                ArgManager.clear(id);
                ChatInputManager.remove(id);
                com.oreo.modulith.dialogs.infra.paper.PaperDialogSender.invalidateNative(id);
            }
        }
    }
}
