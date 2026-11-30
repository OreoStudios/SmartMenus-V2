package com.oreo.modulith.integrations.api;

import com.oreo.modulith.integrations.api.items.ItemProvider;
import dev.oreo.modulith.core.ModuleApi;

@ModuleApi("items")
public interface IntegrationApi {
    ItemProvider items();
    void reloadHooks();
    void refreshOreoIfPresent();
    boolean hasOreoEconomy();
}
