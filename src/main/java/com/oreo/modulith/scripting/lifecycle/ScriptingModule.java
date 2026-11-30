package com.oreo.modulith.scripting.lifecycle;

import com.oreo.modulith.scripting.api.ScriptingApi;
import com.oreo.modulith.scripting.api.ScriptingFactory;
import com.oreo.modulith.scripting.api.ScriptingParameters;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("scripting")
public final class ScriptingModule implements MinecraftModule {
    private final ScriptingParameters parameters;

    public ScriptingModule(ScriptingParameters parameters) {
        this.parameters = parameters;
    }

    @Override public void enable(ModuleContext context) {
        context.services().publish(ScriptingApi.class, ScriptingFactory.create(parameters));
    }
}
