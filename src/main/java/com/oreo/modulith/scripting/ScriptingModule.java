package com.oreo.modulith.scripting;

import com.oreo.SmartMenus;
import com.oreo.modulith.scripting.api.ScriptingApi;
import com.oreo.script.SmartMenusScriptEngine;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("scripting")
public final class ScriptingModule implements MinecraftModule {
    private final SmartMenus plugin;

    public ScriptingModule(SmartMenus plugin) {
        this.plugin = plugin;
    }

    @Override
    public void enable(ModuleContext context) {
        SmartMenusScriptEngine engine = new SmartMenusScriptEngine(plugin);
        context.services().publish(ScriptingApi.class, () -> engine);
    }
}
