package com.oreo.modulith.integrations.infra;

import com.oreo.modulith.integrations.api.IntegrationApi;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.event.server.PluginDisableEvent;

public final class OreoPluginListener implements Listener {
    private final IntegrationApi integrations;
    public OreoPluginListener(IntegrationApi integrations) { this.integrations = integrations; }
    @EventHandler public void onEnable(PluginEnableEvent event) {
        if (matches(event.getPlugin().getName())) integrations.refreshOreoIfPresent();
        else if (event.getPlugin().getName().equalsIgnoreCase("Vault")) integrations.reloadHooks();
    }
    @EventHandler public void onDisable(PluginDisableEvent event) {
        if (matches(event.getPlugin().getName())) integrations.resetOreo();
        else if (event.getPlugin().getName().equalsIgnoreCase("Vault")) integrations.reloadHooks();
    }
    private static boolean matches(String name) {
        return name.equalsIgnoreCase("OEssentials") || name.equalsIgnoreCase("OreoEssentials");
    }
}
