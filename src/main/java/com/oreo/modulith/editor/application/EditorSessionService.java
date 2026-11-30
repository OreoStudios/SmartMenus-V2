package com.oreo.modulith.editor.application;

import com.oreo.modulith.editor.api.model.EditorSession;
import com.oreo.modulith.editor.api.EditorSessions;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class EditorSessionService implements EditorSessions {
    private final ConcurrentHashMap<UUID, EditorSession> sessions = new ConcurrentHashMap<>();
    @Override public EditorSession get(UUID playerId) { return sessions.get(playerId); }
    @Override public EditorSession getOrCreate(UUID playerId) {
        return sessions.computeIfAbsent(playerId, EditorSession::new);
    }
    @Override public void remove(UUID playerId) { sessions.remove(playerId); }
    @Override public void clear() { sessions.clear(); }
}
