package com.oreo.modulith.editor.api;

import com.oreo.SmartMenus;
import com.oreo.modulith.editor.infra.bukkit.EditorManager;
import java.util.Objects;
import java.util.function.Consumer;

public record EditorParameters(SmartMenus plugin, Consumer<EditorManager> bridge) {
    public EditorParameters {
        Objects.requireNonNull(plugin);
        Objects.requireNonNull(bridge);
    }
}
