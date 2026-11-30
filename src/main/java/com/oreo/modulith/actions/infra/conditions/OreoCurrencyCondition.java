package com.oreo.modulith.actions.infra.conditions;

import com.oreo.SmartMenus;
import com.oreo.modulith.actions.api.conditions.Condition;
import com.oreo.modulith.actions.api.conditions.ConditionType;
import com.oreo.modulith.integrations.api.EssentialsApi.Currency;
import org.bukkit.entity.Player;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

/** Supports both registered OEssentials currencies and the legacy adapter. */
public class OreoCurrencyCondition implements Condition {
    private record Balance(double value, long time) {}
    private final SmartMenus plugin;
    private final String currencyId;
    private final double amount;
    // Rendering may use a short-lived display snapshot. Authorization always reads fresh data.
    private final ConcurrentMap<UUID, Balance> snapshots = new ConcurrentHashMap<>();
    private final ConcurrentMap<UUID, Boolean> refreshing = new ConcurrentHashMap<>();

    public OreoCurrencyCondition(SmartMenus plugin, String currencyId, double amount) {
        this.plugin = plugin;
        this.currencyId = currencyId;
        this.amount = amount;
    }
    private Currency currency() {
        var api = plugin.getEssentialsApi();
        return api == null ? null : api.currency(currencyId);
    }
    private boolean valid() { return Double.isFinite(amount) && amount >= 0; }
    private void remember(UUID id, Double balance) {
        if (balance == null || !Double.isFinite(balance)) { snapshots.remove(id); return; }
        if (snapshots.size() >= 1024) snapshots.clear();
        snapshots.put(id, new Balance(balance, System.nanoTime()));
    }
    private Balance snapshot(UUID id) {
        Balance b = snapshots.get(id);
        return b != null && System.nanoTime() - b.time() < TimeUnit.SECONDS.toNanos(3) ? b : null;
    }

    @Override public boolean requiresAsync() { return true; }
    @Override public boolean check(Player player) {
        if (!valid()) return false;
        try {
            Currency c = currency();
            if (c == null) return false;
            UUID id = player.getUniqueId();
            Balance previous = snapshot(id);
            if (previous != null) return previous.value() >= amount;
            if (refreshing.putIfAbsent(id, true) == null) {
                try {
                    c.balance(id).whenComplete((value, error) -> {
                        if (error == null) remember(id, value);
                        else snapshots.remove(id);
                        refreshing.remove(id);
                    });
                } catch (RuntimeException e) { refreshing.remove(id); }
            }
            Balance current = snapshot(id);
            return current != null && current.value() >= amount;
        } catch (RuntimeException e) { return false; }
    }
    @Override public CompletableFuture<Boolean> checkAsync(Player player, Executor executor) {
        Currency c = currency();
        if (c == null || !valid()) return CompletableFuture.completedFuture(false);
        UUID id = player.getUniqueId();
        return c.balance(id).handle((value, error) -> {
            if (error != null) { snapshots.remove(id); return false; }
            remember(id, value);
            return value != null && Double.isFinite(value) && value >= amount;
        });
    }
    /** Synchronous callers must never initiate an unawaited debit. */
    @Override public boolean take(Player player) { return false; }
    @Override public CompletableFuture<Boolean> takeAsync(Player player, Executor executor) {
        Currency c = currency();
        if (c == null || !valid()) return CompletableFuture.completedFuture(false);
        if (amount == 0) return checkAsync(player, executor);
        UUID id = player.getUniqueId();
        snapshots.remove(id);
        return c.withdraw(id, amount).handle((ok, error) -> {
            snapshots.remove(id);
            return error == null && Boolean.TRUE.equals(ok);
        });
    }
    @Override public String getErrorMessage(Player player) {
        try {
            var api = plugin.getEssentialsApi();
            if (api == null) return plugin.getMessageManager().getMessage("conditions.oreo_currency.unavailable", player);
            Currency c = api.currency(currencyId);
            if (c == null) return plugin.getMessageManager().getMessage("conditions.oreo_currency.currency_not_found", player,
                    Map.of("currency", currencyId == null ? "" : currencyId));
            Balance balance = snapshot(player.getUniqueId());
            if (balance != null) return plugin.getMessageManager().getMessage("conditions.oreo_currency.insufficient", player,
                    Map.of("currency", c.name(), "amount", c.format(amount), "balance", c.format(balance.value())));
        } catch (RuntimeException ignored) { }
        return plugin.getMessageManager().getMessage("conditions.oreo_currency.failed_check", player);
    }
    @Override public ConditionType getType() { return ConditionType.OREO_CURRENCY; }
}
