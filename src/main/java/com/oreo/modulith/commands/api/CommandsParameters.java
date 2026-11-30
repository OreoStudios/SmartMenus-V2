package com.oreo.modulith.commands.api;

import com.oreo.SmartMenus;
import java.util.Objects;
import java.util.function.Consumer;

public record CommandsParameters(SmartMenus plugin, Consumer<CommandRegistryApi> bridge,
                                 Runnable start, Runnable stop) {
    public CommandsParameters {
        Objects.requireNonNull(plugin);
        Objects.requireNonNull(bridge);
        Objects.requireNonNull(start);
        Objects.requireNonNull(stop);
    }
}
