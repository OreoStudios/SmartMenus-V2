package com.oreo.modulith.integrations.api;

import com.oreo.modulith.integrations.api.items.ItemProvider;
import dev.oreo.modulith.core.ModuleApi;

@ModuleApi("items")
public interface IntegrationApi {
    ItemProvider items();
    EssentialsApi essentials();
    void resetOreo();
    void reloadHooks();
    void refreshOreoIfPresent();
    boolean hasOreoEconomy();
}
