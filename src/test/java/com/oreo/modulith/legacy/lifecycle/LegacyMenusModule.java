package com.oreo.modulith.legacy.lifecycle;

import com.oreo.modulith.scripting.api.ScriptingApi;
import com.oreo.modulith.scripting.api.compat.SmartMenusScriptEngine;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;
import java.util.Objects;

/** Transitional lifecycle; not independently restartable on a live server. */
@PluginModule("legacy-menus")
public final class LegacyMenusModule implements MinecraftModule {
    private final LegacyParameters parameters;
    private final ScriptingApi scripting;

    public LegacyMenusModule(LegacyParameters parameters, ScriptingApi scripting) {
        this.parameters = Objects.requireNonNull(parameters);
        this.scripting = Objects.requireNonNull(scripting);
    }

    @Override public void enable(ModuleContext context) {
        context.lifecycle().onClose(parameters.stop());
        parameters.start().accept(SmartMenusScriptEngine.fromModule(scripting));
    }
}
