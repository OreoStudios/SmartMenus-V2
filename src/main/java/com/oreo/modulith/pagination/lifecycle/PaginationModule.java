package com.oreo.modulith.pagination.lifecycle;

import com.oreo.modulith.pagination.api.*;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("pagination")
public final class PaginationModule implements MinecraftModule {
    private final PaginationParameters parameters;
    public PaginationModule(PaginationParameters parameters) { this.parameters = parameters; }
    @Override public void enable(ModuleContext context) {
        PaginationApi service = PaginationFactory.create();
        DynamicSources sources = DynamicSourceFactory.create();
        context.lifecycle().onClose(() -> parameters.dynamicBridge().accept(null));
        context.services().publish(DynamicSources.class, sources);
        parameters.dynamicBridge().accept(sources);
        context.lifecycle().onClose(service::clear);
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.services().publish(PaginationApi.class, service);
        parameters.bridge().accept(service);
    }
}
