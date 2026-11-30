package com.oreo.modulith.inventory.application;

import com.oreo.SmartMenus;
import com.oreo.modulith.inventory.api.model.GuiDefinition;
import com.oreo.modulith.inventory.api.opening.GuiOpener;
import com.oreo.modulith.inventory.infra.config.GuiRegistry;
import com.oreo.modulith.inventory.api.InventoryApi;
import org.bukkit.entity.Player;
import java.util.Set;

public final class InventoryService implements InventoryApi {
    private final SmartMenus plugin;
    private final GuiRegistry registry;
    public InventoryService(SmartMenus plugin, GuiRegistry registry) {
        this.plugin = plugin;
        this.registry = registry;
    }
    @Override public GuiDefinition find(String id) { return registry.getGui(id); }
    @Override public Set<String> ids() { return java.util.Collections.unmodifiableSet(new java.util.LinkedHashSet<>(registry.getGuiIds())); }
    @Override public java.io.File sourceFile(String id) { return registry.getGuiFile(id); }
    @Override public boolean open(Player viewer, GuiDefinition menu, GuiOpener.OpenOptions options, Player target) {
        return GuiOpener.open(plugin, viewer, menu, options, target);
    }
    @Override public void reload() { registry.reload(); }
}
