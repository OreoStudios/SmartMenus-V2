package com.oreo.modulith.animations.api;

import com.oreo.modulith.animations.application.AnimationSessionService;
import dev.oreo.modulith.core.ModuleApi;

@ModuleApi("sessions")
public final class AnimationSessionFactory {
    private AnimationSessionFactory() {}
    public static AnimationSessions create() { return new AnimationSessionService(); }
}
