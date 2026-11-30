package com.oreo.modulith.dialogs.lifecycle;

import com.oreo.modulith.dialogs.api.*;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("dialogs")
public final class DialogsModule implements MinecraftModule {
    private final DialogParameters parameters;
    public DialogsModule(DialogParameters parameters) { this.parameters = parameters; }
    @Override public void enable(ModuleContext context) {
        DialogSessions sessions = DialogSessionFactory.create();
        context.lifecycle().onClose(sessions::clear);
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.services().publish(DialogSessions.class, sessions);
        parameters.bridge().accept(sessions);
    }
}
