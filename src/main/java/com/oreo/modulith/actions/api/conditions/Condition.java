package com.oreo.modulith.actions.api.conditions;

import org.bukkit.entity.Player;

public interface Condition {
    boolean check(Player player);
    boolean take(Player player);
    String getErrorMessage(Player player);
    ConditionType getType();

    default boolean requiresAsync() { return false; }
    default java.util.concurrent.CompletableFuture<Boolean> checkAsync(Player player, java.util.concurrent.Executor executor) {
        return java.util.concurrent.CompletableFuture.completedFuture(check(player));
    }
    default java.util.concurrent.CompletableFuture<Boolean> takeAsync(Player player, java.util.concurrent.Executor executor) {
        return java.util.concurrent.CompletableFuture.completedFuture(take(player));
    }
}
