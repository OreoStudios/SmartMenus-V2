package com.oreo.modulith.actions.domain.conditions;

import com.oreo.modulith.actions.api.conditions.Condition;
import com.oreo.modulith.actions.api.conditions.ConditionType;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class CompositeCondition implements Condition {

    private final List<Condition> conditions;
    private final boolean isOr;
    private final int minimum;

    public CompositeCondition(List<Condition> conditions, boolean isOr, int minimum) {
        this.conditions = conditions != null ? conditions : new ArrayList<>();
        this.isOr = isOr;
        this.minimum = minimum;
    }

    @Override
    public boolean check(Player player) {
        if (isOr) {
            int passed = 0;
            for (Condition c : conditions) {
                if (c.check(player)) passed++;
                if (passed >= minimum) return true;
            }
            return false;
        } else {
            for (Condition c : conditions) {
                if (!c.check(player)) return false;
            }
            return true;
        }
    }

    @Override
    public boolean take(Player player) {
        if (isOr) {

            for (Condition c : conditions) {
                if (c.check(player)) {
                    c.take(player);
                }
            }
        } else {
            for (Condition c : conditions) {
                if (!c.take(player)) return false;
            }
        }
        return true;
    }

    @Override
    public String getErrorMessage(Player player) {
        List<String> errors = new ArrayList<>();
        for (Condition c : conditions) {
            if (!c.check(player)) {
                String msg = c.getErrorMessage(player);
                if (msg != null && !msg.isEmpty()) {
                    errors.add(msg);
                }
            }
        }
        if (isOr) {
            return "You need at least " + minimum + " of the following: " + String.join(", ", errors);
        } else {
            return String.join(" | ", errors);
        }
    }

    @Override public boolean requiresAsync() {
        return conditions.stream().anyMatch(Condition::requiresAsync);
    }

    private java.util.concurrent.CompletableFuture<List<Condition>> passing(Player player, java.util.concurrent.Executor executor) {
        var chain = java.util.concurrent.CompletableFuture.completedFuture(new ArrayList<Condition>());
        for (Condition condition : conditions) {
            chain = chain.thenComposeAsync(passed -> {
                if (isOr && passed.size() >= minimum) return java.util.concurrent.CompletableFuture.completedFuture(passed);
                return condition.checkAsync(player, executor).thenApply(ok -> {
                    if (Boolean.TRUE.equals(ok)) passed.add(condition);
                    return passed;
                });
            }, executor);
        }
        return chain.thenApply(passed -> passed);
    }

    @Override public java.util.concurrent.CompletableFuture<Boolean> checkAsync(Player player, java.util.concurrent.Executor executor) {
        return passing(player, executor).thenApply(passed -> passed.size() >= (isOr ? minimum : conditions.size()));
    }

    @Override public java.util.concurrent.CompletableFuture<Boolean> takeAsync(Player player, java.util.concurrent.Executor executor) {
        return passing(player, executor).thenComposeAsync(passed -> {
            if (passed.size() < (isOr ? minimum : conditions.size())) return java.util.concurrent.CompletableFuture.completedFuture(false);
            return com.oreo.modulith.actions.api.conditions.ConditionFlow.takeAll(player, passed, executor);
        }, executor);
    }

    @Override
    public ConditionType getType() {
        return null;
    }
}
