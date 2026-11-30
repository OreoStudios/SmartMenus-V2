package com.oreo.modulith.dialogs.api;

import com.oreo.modulith.dialogs.application.DialogSessionService;
import dev.oreo.modulith.core.ModuleApi;

@ModuleApi("sessions")
public final class DialogSessionFactory {
    private DialogSessionFactory() {}
    public static DialogSessions create() { return new DialogSessionService(); }
}
