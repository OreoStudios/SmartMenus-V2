package com.oreo.modulith.dialogs.api;

import java.util.Objects;
import java.util.function.Consumer;

public record DialogParameters(Consumer<DialogSessions> bridge) {
    public DialogParameters { Objects.requireNonNull(bridge); }
}
