package com.oreo.modulith.inventory.api;

import com.oreo.modulith.inventory.api.sessions.ChatInputManager.PendingInput;
import dev.oreo.modulith.core.ModuleApi;
import java.util.Map;
import java.util.UUID;

/** Viewer-scoped menu state, independent of global Bukkit managers. */
@ModuleApi("sessions")
public interface MenuSessionApi {
    Navigation navigation();
    Arguments arguments();
    ChatInputs chatInputs();
    void clear();

    interface Navigation {
        void push(UUID player, String menu);
        String pop(UUID player);
        String peekFirst(UUID player);
        String peekCurrent(UUID player);
        void clear(UUID player);
        int size(UUID player);
    }
    interface Arguments {
        void store(UUID player, Map<String, String> values);
        String get(UUID player, String key);
        Map<String, String> all(UUID player);
        void clear(UUID player);
    }
    interface ChatInputs {
        void await(UUID player, PendingInput input);
        PendingInput get(UUID player);
        void remove(UUID player);
        boolean consume(UUID player, PendingInput expected);
    }
}
