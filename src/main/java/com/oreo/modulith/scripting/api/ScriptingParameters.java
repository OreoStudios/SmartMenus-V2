package com.oreo.modulith.scripting.api;

import java.util.List;
import java.util.Objects;
import org.bukkit.plugin.java.JavaPlugin;
import dev.oreo.modulith.core.ModuleApi;

/** Typed functor input; preserves the existing engine selection order by default. */
@ModuleApi("engine")
public record ScriptingParameters(JavaPlugin plugin, List<String> engineNames) {
    public ScriptingParameters {
        Objects.requireNonNull(plugin);
        engineNames = List.copyOf(engineNames);
        if (engineNames.isEmpty() || engineNames.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("At least one valid script engine name is required");
        }
    }

    public static ScriptingParameters defaults(JavaPlugin plugin) {
        return new ScriptingParameters(plugin, List.of("nashorn", "javascript"));
    }
}
