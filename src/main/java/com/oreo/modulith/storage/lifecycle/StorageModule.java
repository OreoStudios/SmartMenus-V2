package com.oreo.modulith.storage.lifecycle;

import com.oreo.modulith.storage.api.CooldownStorageApi;
import com.oreo.modulith.storage.api.StorageParameters;
import com.oreo.modulith.storage.application.CooldownStorageService;
import com.oreo.modulith.storage.infra.CooldownProviderFactory;
import com.oreo.modulith.storage.application.compat.CooldownManager;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("storage")
public final class StorageModule implements MinecraftModule {
    private final StorageParameters parameters;
    public StorageModule(StorageParameters parameters) { this.parameters = parameters; }
    @Override public void enable(ModuleContext context) {
        var service = new CooldownStorageService(CooldownProviderFactory.create(parameters.plugin()));
        context.lifecycle().onClose(service::shutdown);
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.services().publish(CooldownStorageApi.class, service);
        var gate = new CooldownManager(parameters.plugin(), service);
        context.services().publish(com.oreo.modulith.storage.api.CooldownGate.class, gate);
        parameters.bridge().accept(gate);
    }
}
