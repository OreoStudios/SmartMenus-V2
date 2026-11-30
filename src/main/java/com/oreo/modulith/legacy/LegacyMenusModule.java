package com.oreo.modulith.legacy;

import com.oreo.modulith.scripting.api.ScriptingApi;
import com.oreo.script.SmartMenusScriptEngine;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Compatibility boundary for the existing plugin lifecycle while feature ownership
 * is extracted incrementally. This module is not independently restartable on a live server.
 */
@PluginModule(value = "legacy-menus", dependencies = "scripting::engine")
public final class LegacyMenusModule implements MinecraftModule {
    private final Consumer<SmartMenusScriptEngine> start;
    private final Runnable stop;

    public LegacyMenusModule(Consumer<SmartMenusScriptEngine> start, Runnable stop) {
        this.start = Objects.requireNonNull(start);
        this.stop = Objects.requireNonNull(stop);
    }

    @Override
    public void enable(ModuleContext context) {
        SmartMenusScriptEngine engine = context.services().require(ScriptingApi.class).engine();
        // Register cleanup before startup, so a partially enabled legacy plugin is also cleaned up.
        context.lifecycle().onClose(stop);
        start.accept(engine);
    }
}
