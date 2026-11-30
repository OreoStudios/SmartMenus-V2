package com.oreo.modulith.integrations.infra;

import com.oreo.SmartMenus;
import com.oreo.items.DefaultItemProvider;
import com.oreo.items.ItemProvider;
import com.oreo.modulith.integrations.api.IntegrationApi;

/** Owns the sole item-provider instance used by existing GUI and condition code. */
public final class PaperIntegrationAdapter implements IntegrationApi {
    private final DefaultItemProvider provider;
    public PaperIntegrationAdapter(SmartMenus plugin) { provider = new DefaultItemProvider(plugin); }
    @Override public ItemProvider items() { return provider; }
    @Override public void reloadHooks() { provider.reloadHooks(); }
    @Override public boolean hasOreoEconomy() { return provider.hasOreoEconomy(); }
}
