package com.oreo.modulith.inventory.api;

import dev.oreo.modulith.core.ModuleApi;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.Set;

/** Item-upgrade queries and commands, without exposing the concrete manager. */
@ModuleApi("item-levels")
public interface ItemLevelApi {
    Set<String> getItemIds();
    Set<Integer> getLevels(String itemId);
    int getMinLevel(String itemId);
    int getMaxLevel(String itemId);
    String getItemId(ItemStack item);
    int getItemLevel(ItemStack item);
    ItemStack getItem(String itemId, int level);
    boolean give(Player player, String itemId, int level);
    boolean set(Player player, String itemId, int level);
}
