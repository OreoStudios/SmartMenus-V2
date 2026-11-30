package com.oreo.modulith.actions.lifecycle;

import com.oreo.modulith.actions.api.extension.SmartMenusAPI;
import com.oreo.modulith.actions.api.ActionParameters;
import com.oreo.modulith.actions.api.ActionRegistryApi;
import com.oreo.modulith.actions.api.ActionRegistryFactory;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("actions")
public final class ActionsModule implements MinecraftModule {
    private final ActionParameters parameters;
    public ActionsModule(ActionParameters parameters) { this.parameters = parameters; }
    @Override public void enable(ModuleContext context) {
        var registry = ActionRegistryFactory.create();
        context.lifecycle().onClose(com.oreo.modulith.actions.api.conditions.ConditionFlow::clear);
        context.lifecycle().onClose(registry::clear);
        context.lifecycle().onClose(() -> SmartMenusAPI.shutdown(parameters.plugin()));
        context.services().publish(ActionRegistryApi.class, registry);
        SmartMenusAPI.init(parameters.plugin(), registry);
        var plugin = parameters.plugin();
        context.lifecycle().onClose(() -> plugin.getServer().getMessenger().unregisterOutgoingPluginChannel(plugin, "BungeeCord"));
        plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, "BungeeCord");
    }
}
