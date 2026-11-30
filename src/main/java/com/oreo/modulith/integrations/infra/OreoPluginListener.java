package com.oreo.modulith.integrations.infra;

import com.oreo.modulith.integrations.api.IntegrationApi;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginEnableEvent;

public final class OreoPluginListener implements Listener {
    private final IntegrationApi integrations;
    public OreoPluginListener(IntegrationApi integrations) { this.integrations = integrations; }
    @EventHandler public void onEnable(PluginEnableEvent event) {
        if (event.getPlugin().getName().equalsIgnoreCase("OreoEssentials")) integrations.refreshOreoIfPresent();
    }
}
