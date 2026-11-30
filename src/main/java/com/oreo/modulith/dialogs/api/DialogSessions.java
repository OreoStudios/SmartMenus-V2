package com.oreo.modulith.dialogs.api;

import dev.oreo.modulith.core.ModuleApi;
import java.util.UUID;

/** Single-use native dialog session ownership, including pending scheduled responses. */
@ModuleApi("sessions")
public interface DialogSessions {
    void open(UUID viewer, UUID token);
    boolean claim(UUID viewer, UUID token);
    boolean complete(UUID viewer, UUID token);
    void discard(UUID viewer, UUID token);
    void invalidate(UUID viewer);
    void clear();
}
