package com.oreo.modulith.animations.api;

import com.oreo.modulith.animations.application.playback.AnimationController;
import com.oreo.modulith.animations.api.model.GuiAnimation;
import dev.oreo.modulith.core.ModuleApi;
import java.util.Map;
import java.util.UUID;

/** Viewer-scoped animation ownership; ticking remains on the existing inventory update cycle. */
@ModuleApi("sessions")
public interface AnimationSessions {
    AnimationController open(UUID viewer, Map<String, GuiAnimation> animations);
    AnimationController get(UUID viewer);
    void close(UUID viewer);
    void clear();
}
