package com.oreo.modulith.scripting.api;

import com.oreo.modulith.scripting.application.ScriptingService;
import com.oreo.modulith.scripting.infra.Jsr223ScriptRuntime;
import dev.oreo.modulith.core.ModuleApi;

/** Composition factory shared by the module and the standalone compatibility constructor. */
@ModuleApi("engine")
public final class ScriptingFactory {
    private ScriptingFactory() {}

    public static ScriptingApi create(ScriptingParameters parameters) {
        return new ScriptingService(new Jsr223ScriptRuntime(parameters.plugin(), parameters.engineNames()));
    }
}
