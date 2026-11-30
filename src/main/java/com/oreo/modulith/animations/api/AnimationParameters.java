package com.oreo.modulith.animations.api;

import java.util.Objects;
import java.util.function.Consumer;

/** Compatibility binding for the existing static inventory-provider API. */
public record AnimationParameters(Consumer<AnimationSessions> bridge) {
    public AnimationParameters { Objects.requireNonNull(bridge); }
}
