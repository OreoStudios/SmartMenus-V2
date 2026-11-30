package com.oreo.modulith.inventory.infra.rendering;

import com.oreo.modulith.inventory.infra.rendering.BottomInventoryManager;
import com.oreo.modulith.inventory.api.model.BottomInventoryMode;
import com.oreo.modulith.inventory.api.rendering.BottomInventoryRenderer;
import com.oreo.modulith.inventory.api.model.GuiDefinition;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

public class DefaultBottomInventoryRenderer implements BottomInventoryRenderer {

    @Override
    public void open(Player player, GuiDefinition definition) {
        
    }

    @Override
    public void renderSlot(Player player, int playerSlot, ItemStack item) {
        player.getInventory().setItem(playerSlot, item);
    }

    @Override
    public void close(Player player, Set<Integer> virtualPlayerSlots) {
        BottomInventoryManager.restoreDefault(player);
    }

    @Override
    public BottomInventoryMode getMode() {
        return BottomInventoryMode.DEFAULT;
    }
}
