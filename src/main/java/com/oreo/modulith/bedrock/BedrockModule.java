package com.oreo.modulith.bedrock;

import com.oreo.SmartMenus;
import com.oreo.bedrock.BedrockManager;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;
import java.util.function.Consumer;

@PluginModule(value = "bedrock", dependencies = "legacy-menus")
public final class BedrockModule implements MinecraftModule {
    public record Parameters(SmartMenus plugin, Consumer<BedrockManager> bridge) {}
    private final Parameters parameters;

    public BedrockModule(Parameters parameters) {
        this.parameters = parameters;
    }

    @Override public void enable(ModuleContext context) {
        BedrockManager manager = new BedrockManager(parameters.plugin());
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        parameters.bridge().accept(manager);
    }
}
