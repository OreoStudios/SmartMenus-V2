package com.oreo.modulith.inventory.api;

import com.oreo.modulith.inventory.api.model.GuiDefinition;
import com.oreo.modulith.inventory.api.opening.GuiOpener;
import dev.oreo.modulith.core.ModuleApi;
import org.bukkit.entity.Player;
import java.util.Set;

@ModuleApi("menus")
public interface InventoryApi {
    GuiDefinition find(String id);
    Set<String> ids();
    java.io.File sourceFile(String id);
    boolean open(Player viewer, GuiDefinition menu, GuiOpener.OpenOptions options, Player target);
    void reload();
}
