package com.oreo.modulith.storage.api;

import com.oreo.SmartMenus;
import com.oreo.modulith.storage.application.compat.CooldownManager;
import java.util.Objects;
import java.util.function.Consumer;

/** Typed composition parameters; existing YAML is read after the core module starts. */
public record StorageParameters(SmartMenus plugin, Consumer<CooldownManager> bridge) {
    public StorageParameters {
        Objects.requireNonNull(plugin);
        Objects.requireNonNull(bridge);
    }
}
