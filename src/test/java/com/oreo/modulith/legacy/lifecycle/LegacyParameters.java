package com.oreo.modulith.legacy.lifecycle;

import com.oreo.modulith.scripting.api.compat.SmartMenusScriptEngine;
import java.util.Objects;
import java.util.function.Consumer;

/** Transitional, typed lifecycle hooks for existing SmartMenus managers. */
public record LegacyParameters(Consumer<SmartMenusScriptEngine> start, Runnable stop) {
    public LegacyParameters {
        Objects.requireNonNull(start);
        Objects.requireNonNull(stop);
    }
}
