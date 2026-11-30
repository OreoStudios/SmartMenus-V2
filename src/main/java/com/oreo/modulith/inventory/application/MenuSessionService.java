package com.oreo.modulith.inventory.application;

import com.oreo.modulith.inventory.api.sessions.ChatInputManager.PendingInput;
import com.oreo.modulith.inventory.api.MenuSessionApi;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicBoolean;

public final class MenuSessionService implements MenuSessionApi {
    private final Map<UUID, Deque<String>> histories = new ConcurrentHashMap<>();
    private final Map<UUID, Map<String, String>> arguments = new ConcurrentHashMap<>();
    private final Map<UUID, PendingInput> inputs = new ConcurrentHashMap<>();

    private final Navigation navigation = new Navigation() {
        @Override public void push(UUID player, String menu) {
            histories.compute(player, (id, history) -> {
                Deque<String> stack = history == null ? new ConcurrentLinkedDeque<>() : history;
                stack.push(menu);
                return stack;
            });
        }
        @Override public String pop(UUID player) {
            Deque<String> stack = histories.get(player);
            return stack == null ? null : stack.poll();
        }
        @Override public String peekFirst(UUID player) {
            Deque<String> stack = histories.get(player);
            return stack == null ? null : stack.peekLast();
        }
        @Override public String peekCurrent(UUID player) {
            Deque<String> stack = histories.get(player);
            return stack == null ? null : stack.peek();
        }
        @Override public void clear(UUID player) { histories.remove(player); }
        @Override public int size(UUID player) {
            Deque<String> stack = histories.get(player);
            return stack == null ? 0 : stack.size();
        }
    };
    private final Arguments argumentStore = new Arguments() {
        @Override public void store(UUID player, Map<String, String> values) {
            arguments.put(player, Collections.unmodifiableMap(new LinkedHashMap<>(values)));
        }
        @Override public String get(UUID player, String key) { return all(player).get(key); }
        @Override public Map<String, String> all(UUID player) { return arguments.getOrDefault(player, Map.of()); }
        @Override public void clear(UUID player) { arguments.remove(player); }
    };
    private final ChatInputs chatInputs = new ChatInputs() {
        @Override public void await(UUID player, PendingInput input) { inputs.put(player, input); }
        @Override public PendingInput get(UUID player) { return inputs.get(player); }
        @Override public void remove(UUID player) { inputs.remove(player); }
        @Override public boolean consume(UUID player, PendingInput expected) {
            AtomicBoolean consumed = new AtomicBoolean();
            inputs.computeIfPresent(player, (id, current) -> {
                if (current != expected) return current;
                consumed.set(true);
                return null;
            });
            return consumed.get();
        }
    };
    @Override public Navigation navigation() { return navigation; }
    @Override public Arguments arguments() { return argumentStore; }
    @Override public ChatInputs chatInputs() { return chatInputs; }
    @Override public void clear() { histories.clear(); arguments.clear(); inputs.clear(); }
}
