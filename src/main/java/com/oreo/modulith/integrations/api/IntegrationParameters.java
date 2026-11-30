package com.oreo.modulith.integrations.api;

import com.oreo.SmartMenus;
import java.util.Objects;
import java.util.function.Consumer;

public record IntegrationParameters(SmartMenus plugin, Consumer<IntegrationApi> bridge) {
    public IntegrationParameters {
        Objects.requireNonNull(plugin);
        Objects.requireNonNull(bridge);
    }
}
