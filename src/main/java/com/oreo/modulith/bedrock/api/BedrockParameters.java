package com.oreo.modulith.bedrock.api;

import com.oreo.SmartMenus;
import com.oreo.modulith.bedrock.application.forms.BedrockManager;
import java.util.Objects;
import java.util.function.Consumer;

public record BedrockParameters(SmartMenus plugin, Consumer<BedrockManager> bridge) {
    public BedrockParameters {
        Objects.requireNonNull(plugin);
        Objects.requireNonNull(bridge);
    }
}
