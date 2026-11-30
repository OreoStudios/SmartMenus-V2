package com.oreo.modulith.integrations.infra;

import com.oreo.SmartMenus;
import com.oreo.modulith.integrations.infra.items.DefaultItemProvider;
import com.oreo.modulith.integrations.api.items.ItemProvider;
import com.oreo.modulith.integrations.api.IntegrationApi;
import com.oreo.modulith.integrations.api.OreoIntegrationReady;
import org.bukkit.Bukkit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/** Owns the sole item-provider instance used by existing GUI and condition code. */
public final class PaperIntegrationAdapter implements IntegrationApi {
    private final DefaultItemProvider provider;
    private final SmartMenus plugin;
    private final Consumer<OreoIntegrationReady> events;
    private final AtomicBoolean ready = new AtomicBoolean();
    public PaperIntegrationAdapter(SmartMenus plugin, Consumer<OreoIntegrationReady> events) {
        this.plugin = plugin;
        this.events = events;
        provider = new DefaultItemProvider(plugin);
    }
    @Override public com.oreo.modulith.integrations.api.EssentialsApi essentials() { return provider.essentials(); }
    @Override public void resetOreo() { ready.set(false); provider.reloadHooks(); }
    @Override public void refreshOreoIfPresent() {
        var oreo = Bukkit.getPluginManager().getPlugin("OEssentials");
        if (oreo == null || !oreo.isEnabled()) oreo = Bukkit.getPluginManager().getPlugin("OreoEssentials");
        if (oreo == null || !oreo.isEnabled() || !ready.compareAndSet(false, true)) return;
        try {
            provider.reloadHooks();
            plugin.getLogger().info("Detected " + oreo.getName() + ". Enabling essentials hooks...");
            events.accept(new OreoIntegrationReady(provider.hasOreoEconomy()));
        } catch (RuntimeException | LinkageError failure) {
            ready.set(false);
            throw failure;
        }
    }
    @Override public ItemProvider items() { return provider; }
    @Override public void reloadHooks() { provider.reloadHooks(); }
    @Override public boolean hasOreoEconomy() { return provider.hasOreoEconomy(); }
}
