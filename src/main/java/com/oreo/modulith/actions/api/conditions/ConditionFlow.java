package com.oreo.modulith.actions.api.conditions;

import com.oreo.SmartMenus;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** Sequential condition evaluation on the player's owning thread; no blocking on currency storage. */
public final class ConditionFlow {
    private static final ConcurrentMap<UUID, Object> PURCHASES = new ConcurrentHashMap<>();
    private ConditionFlow() {}
    public static void clear() { PURCHASES.clear(); }

    public static CompletableFuture<Condition> firstFailure(Player player, List<Condition> conditions, Executor executor) {
        CompletableFuture<Condition> chain = CompletableFuture.completedFuture(null);
        for (Condition condition : conditions) {
            chain = chain.thenComposeAsync(failed -> failed != null
                    ? CompletableFuture.completedFuture(failed)
                    : condition.checkAsync(player, executor).thenApply(ok -> Boolean.TRUE.equals(ok) ? null : condition), executor);
        }
        return chain;
    }
    public static CompletableFuture<Boolean> takeAll(Player player, List<Condition> conditions, Executor executor) {
        CompletableFuture<Boolean> chain = CompletableFuture.completedFuture(true);
        for (Condition condition : conditions) {
            chain = chain.thenComposeAsync(ok -> Boolean.TRUE.equals(ok) ? condition.takeAsync(player, executor)
                    : CompletableFuture.completedFuture(false), executor);
        }
        return chain;
    }

    private static Executor playerExecutor(SmartMenus plugin, Player player, Runnable retired) {
        return task -> {
            if (!plugin.isEnabled()) { retired.run(); throw new RejectedExecutionException("SmartMenus disabled"); }
            if (Bukkit.isOwnedByCurrentRegion(player)) {
                if (!player.isOnline()) { retired.run(); throw new RejectedExecutionException("Player offline"); }
                task.run();
            } else {
                var scheduled = player.getScheduler().run(plugin, ignored -> {
                    if (player.isOnline() && plugin.isEnabled()) task.run();
                    else retired.run();
                }, retired);
                if (scheduled == null) { retired.run(); throw new RejectedExecutionException("Player retired"); }
            }
        };
    }

    public static void check(SmartMenus plugin, Player player, List<Condition> conditions, Runnable passed) {
        Executor executor = playerExecutor(plugin, player, () -> {});
        firstFailure(player, conditions, executor).whenCompleteAsync((failed, error) -> {
            if (error != null) player.sendMessage("Condition check failed. Please try again.");
            else if (failed != null) player.sendMessage(failed.getErrorMessage(player));
            else passed.run();
        }, executor);
    }

    public static void purchase(SmartMenus plugin, Player player, List<Condition> conditions, Runnable reward) {
        UUID id = player.getUniqueId();
        Object token = new Object();
        if (PURCHASES.putIfAbsent(id, token) != null) {
            player.sendMessage("A menu transaction is already in progress.");
            return;
        }
        Runnable release = () -> PURCHASES.remove(id, token);
        Executor executor = playerExecutor(plugin, player, release);
        try {
            firstFailure(player, conditions, executor).thenComposeAsync(failed -> {
                if (failed != null) {
                    player.sendMessage(failed.getErrorMessage(player));
                    return CompletableFuture.completedFuture(false);
                }
                return takeAll(player, conditions, executor).thenApplyAsync(paid -> {
                    if (!Boolean.TRUE.equals(paid)) player.sendMessage("Payment failed. Transaction cancelled.");
                    return paid;
                }, executor);
            }, executor).whenCompleteAsync((paid, error) -> {
                try {
                    if (error != null) {
                        plugin.getLogger().warning("Menu payment failed: " + error.getMessage());
                        player.sendMessage("Payment failed. Transaction cancelled.");
                    } else if (Boolean.TRUE.equals(paid)) reward.run();
                } finally { release.run(); }
            }, executor).exceptionally(error -> { release.run(); return null; });
        } catch (RuntimeException e) {
            release.run();
            throw e;
        }
    }
}
