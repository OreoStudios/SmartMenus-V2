package com.oreo.modulith.core;

import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;
import java.util.Objects;

@PluginModule("core")
public final class CoreModule implements MinecraftModule {
    private final Runnable initialize;

    public CoreModule(Runnable initialize) {
        this.initialize = Objects.requireNonNull(initialize);
    }

    @Override public void enable(ModuleContext context) {
        initialize.run();
    }
}
