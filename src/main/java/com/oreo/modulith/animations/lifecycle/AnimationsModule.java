package com.oreo.modulith.animations.lifecycle;

import com.oreo.modulith.animations.api.*;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("animations")
public final class AnimationsModule implements MinecraftModule {
    private final AnimationParameters parameters;
    public AnimationsModule(AnimationParameters parameters) { this.parameters = parameters; }
    @Override public void enable(ModuleContext context) {
        AnimationSessions service = AnimationSessionFactory.create();
        context.lifecycle().onClose(service::clear);
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.services().publish(AnimationSessions.class, service);
        parameters.bridge().accept(service);
    }
}
