package com.oreo.modulith.storage;

import com.oreo.SmartMenus;
import com.oreo.util.CooldownManager;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;
import java.util.function.Consumer;

@PluginModule(value = "storage", dependencies = "core")
public final class StorageModule implements MinecraftModule {
    public record Parameters(SmartMenus plugin, Consumer<CooldownManager> bridge) {}
    private final Parameters parameters;

    public StorageModule(Parameters parameters) {
        this.parameters = parameters;
    }

    @Override public void enable(ModuleContext context) {
        CooldownManager manager = new CooldownManager(parameters.plugin());
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.lifecycle().onClose(manager::save);
        parameters.bridge().accept(manager);
    }
}
