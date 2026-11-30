package com.oreo.modulith.editor.lifecycle;

import com.oreo.modulith.editor.infra.bukkit.EditorManager;
import com.oreo.modulith.editor.api.*;
import com.oreo.modulith.editor.infra.EditorListeners;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("editor")
public final class EditorModule implements MinecraftModule {
    private final EditorParameters parameters;
    public EditorModule(EditorParameters parameters) { this.parameters = parameters; }
    @Override public void enable(ModuleContext context) {
        var sessions = EditorSessionFactory.create();
        var manager = new EditorManager(parameters.plugin(), sessions);
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.lifecycle().onClose(sessions::clear);
        EditorListeners.register(parameters.plugin(), manager, context.lifecycle());
        context.services().publish(EditorApi.class, manager);
        context.services().publish(EditorSessions.class, sessions);
        parameters.bridge().accept(manager);
    }
}
