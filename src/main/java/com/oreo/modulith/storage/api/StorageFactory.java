package com.oreo.modulith.storage.api;

import com.oreo.SmartMenus;
import com.oreo.modulith.storage.application.CooldownStorageService;
import com.oreo.modulith.storage.infra.CooldownProviderFactory;
import com.oreo.modulith.storage.api.provider.CooldownProvider;
import dev.oreo.modulith.core.ModuleApi;

/** Compatibility entry point for constructing a standalone cooldown manager. */
@ModuleApi("cooldowns")
public final class StorageFactory {
    private StorageFactory() {}
    public static CooldownProvider create(SmartMenus plugin) {
        return new CooldownStorageService(CooldownProviderFactory.create(plugin));
    }
}
