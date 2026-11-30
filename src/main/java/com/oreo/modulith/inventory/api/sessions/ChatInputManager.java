package com.oreo.modulith.inventory.api.sessions;

import com.oreo.modulith.actions.api.execution.Action;
import com.oreo.modulith.inventory.api.MenuSessionApi.ChatInputs;
import com.oreo.modulith.inventory.api.MenuSessionFactory;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Public compatibility facade for runtime-owned chat prompts. */
public final class ChatInputManager {
    public record PendingInput(
            String guiId,
            String promptMessage,
            String inputType,
            String cancelWord,
            List<Action> onComplete,
            Map<String, String> baseVars
    ) {}


    private static volatile ChatInputs service = MenuSessionFactory.create().chatInputs();
    private ChatInputManager() {}
    public static void bind(ChatInputs replacement) { service = replacement == null ? MenuSessionFactory.create().chatInputs() : replacement; }
    public static void await(UUID id, PendingInput input) { service.await(id, input); }
    public static PendingInput get(UUID id) { return service.get(id); }
    public static void remove(UUID id) { service.remove(id); }
    public static boolean consume(UUID id, PendingInput expected) { return service.consume(id, expected); }
    public static boolean isAwaiting(UUID id) { return service.get(id) != null; }
}
