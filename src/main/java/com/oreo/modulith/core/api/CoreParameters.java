package com.oreo.modulith.core.api;

import com.oreo.SmartMenus;
import com.oreo.util.MessageManager;
import java.util.Objects;
import java.util.function.Consumer;

public record CoreParameters(SmartMenus plugin, Consumer<MessageManager> messages) {
    public CoreParameters {
        Objects.requireNonNull(plugin);
        Objects.requireNonNull(messages);
    }
}
