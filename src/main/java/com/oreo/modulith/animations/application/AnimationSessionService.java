package com.oreo.modulith.animations.application;

import com.oreo.modulith.animations.application.playback.AnimationController;
import com.oreo.modulith.animations.api.model.GuiAnimation;
import com.oreo.modulith.animations.api.AnimationSessions;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** One independent controller per viewer; no scheduler or Player reference is retained. */
public final class AnimationSessionService implements AnimationSessions {
    private final Map<UUID, AnimationController> sessions = new ConcurrentHashMap<>();

    @Override public AnimationController open(UUID viewer, Map<String, GuiAnimation> animations) {
        AnimationController controller = new AnimationController();
        animations.forEach(controller::register);
        sessions.put(viewer, controller);
        return controller;
    }
    @Override public AnimationController get(UUID viewer) { return sessions.get(viewer); }
    @Override public void close(UUID viewer) { sessions.remove(viewer); }
    @Override public void clear() { sessions.clear(); }
}
