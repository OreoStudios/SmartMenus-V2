package com.oreo.modulith.commands.application;

import com.oreo.modulith.commands.api.CommandRegistryApi;
import com.oreo.modulith.integrations.api.OreoIntegrationReady;
import com.oreo.modulith.inventory.api.InventoryApi;
import dev.oreo.modulith.core.ModuleListener;

/** Rebuild menu definitions and aliases on the synchronous integration-ready event. */
public final class OreoReadyHandler {
    private final InventoryApi inventory;
    private final CommandRegistryApi commands;
    public OreoReadyHandler(InventoryApi inventory, CommandRegistryApi commands) {
        this.inventory = inventory;
        this.commands = commands;
    }
    @ModuleListener(id = "smartmenus.commands.oreo-ready")
    public void onReady(OreoIntegrationReady event) {
        commands.unregisterAll();
        inventory.reload();
        commands.registerAll();
    }
}
