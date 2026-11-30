package com.oreo.modulith.bedrock.lifecycle;

import com.oreo.modulith.bedrock.application.forms.BedrockManager;
import com.oreo.modulith.bedrock.api.*;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("bedrock")
public final class BedrockModule implements MinecraftModule {
    private final BedrockParameters parameters;
    public BedrockModule(BedrockParameters parameters) { this.parameters = parameters; }
    @Override public void enable(ModuleContext context) {
        BedrockIdentity identity = BedrockIdentityFactory.create(parameters.plugin());
        var manager = new BedrockManager(parameters.plugin(), identity);
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.services().publish(BedrockIdentity.class, identity);
        context.services().publish(BedrockApi.class, manager);
        parameters.bridge().accept(manager);
    }
}
