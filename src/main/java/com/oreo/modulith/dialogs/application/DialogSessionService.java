package com.oreo.modulith.dialogs.application;

import com.oreo.modulith.dialogs.api.DialogSessions;
import com.oreo.modulith.dialogs.domain.DialogSession;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DialogSessionService implements DialogSessions {
    private final ConcurrentHashMap<UUID, DialogSession> sessions = new ConcurrentHashMap<>();
    @Override public void open(UUID viewer, UUID token) {
        sessions.put(viewer, new DialogSession(token, false));
    }
    @Override public boolean claim(UUID viewer, UUID token) {
        return sessions.replace(viewer, new DialogSession(token, false), new DialogSession(token, true));
    }
    @Override public boolean complete(UUID viewer, UUID token) {
        return sessions.remove(viewer, new DialogSession(token, true));
    }
    @Override public void discard(UUID viewer, UUID token) {
        sessions.computeIfPresent(viewer, (id, session) -> session.token().equals(token) ? null : session);
    }
    @Override public void invalidate(UUID viewer) { sessions.remove(viewer); }
    @Override public void clear() { sessions.clear(); }
}
