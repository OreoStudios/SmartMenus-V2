package com.oreo.modulith.editor.api;

import com.oreo.modulith.editor.application.EditorSessionService;
import dev.oreo.modulith.core.ModuleApi;

@ModuleApi("sessions")
public final class EditorSessionFactory {
    private EditorSessionFactory() {}
    public static EditorSessions create() { return new EditorSessionService(); }
}
