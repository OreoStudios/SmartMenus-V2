package com.oreo.modulith.actions;

import com.oreo.SmartMenus;
import com.oreo.api.SmartMenusAPI;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule(value = "actions", dependencies = "scripting")
public final class ActionsModule implements MinecraftModule {
    private final SmartMenus plugin;

    public ActionsModule(SmartMenus plugin) {
        this.plugin = plugin;
    }

    @Override public void enable(ModuleContext context) {
        SmartMenusAPI.init(plugin);
        context.lifecycle().onClose(() -> SmartMenusAPI.shutdown(plugin));
    }
}
