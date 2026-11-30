package com.oreo.modulith.editor.api;

import com.oreo.modulith.editor.api.model.EditorSession;
import dev.oreo.modulith.core.ModuleApi;
import java.util.UUID;

@ModuleApi("sessions")
public interface EditorSessions {
    EditorSession get(UUID playerId);
    EditorSession getOrCreate(UUID playerId);
    void remove(UUID playerId);
    void clear();
}
