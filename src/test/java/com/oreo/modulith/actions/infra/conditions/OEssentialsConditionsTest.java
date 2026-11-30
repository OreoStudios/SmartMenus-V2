package com.oreo.modulith.actions.infra.conditions;

import com.oreo.SmartMenus;
import com.oreo.modulith.integrations.api.EssentialsApi;
import com.oreo.modulith.actions.api.conditions.ConditionFlow;
import com.oreo.modulith.actions.domain.conditions.CompositeCondition;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OEssentialsConditionsTest {
    @Test
    void paymentWaitsForWithdrawalAndSuppressesConcurrentClicks() {
        var plugin = mock(SmartMenus.class);
        var player = mock(Player.class);
        var api = mock(EssentialsApi.class);
        var currency = mock(EssentialsApi.Currency.class);
        UUID id = UUID.randomUUID();
        when(plugin.isEnabled()).thenReturn(true);
        when(player.isOnline()).thenReturn(true);
        when(player.getUniqueId()).thenReturn(id);
        when(plugin.getEssentialsApi()).thenReturn(api);
        when(api.currency("gems")).thenReturn(currency);
        var balance = new CompletableFuture<Double>();
        var withdrawal = new CompletableFuture<Boolean>();
        when(currency.balance(id)).thenReturn(balance);
        when(currency.withdraw(id, 50)).thenReturn(withdrawal);
        var condition = new OreoCurrencyCondition(plugin, "gems", 50);
        AtomicInteger rewards = new AtomicInteger();
        try (var bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(() -> Bukkit.isOwnedByCurrentRegion(player)).thenReturn(true);
            ConditionFlow.purchase(plugin, player, List.of(condition), rewards::incrementAndGet);
            assertEquals(0, rewards.get());
            verify(currency, never()).withdraw(any(), anyDouble());
            balance.complete(100.0);
            verify(currency).withdraw(id, 50);
            assertEquals(0, rewards.get());
            ConditionFlow.purchase(plugin, player, List.of(condition), rewards::incrementAndGet);
            verify(currency, times(1)).withdraw(id, 50);
            withdrawal.complete(true);
            assertEquals(1, rewards.get());
            assertFalse(condition.take(player)); // sync call cannot trigger a debit
            verify(currency, times(1)).withdraw(id, 50);

            when(currency.withdraw(id, 50)).thenReturn(CompletableFuture.completedFuture(false));
            ConditionFlow.purchase(plugin, player, List.of(condition), rewards::incrementAndGet);
            assertEquals(1, rewards.get());
        } finally {
            ConditionFlow.clear();
        }
    }

    @Test
    void invalidAmountMissingCurrencyAndFailedReadNeverPay() {
        var plugin = mock(SmartMenus.class);
        var player = mock(Player.class);
        UUID id = UUID.randomUUID();
        when(player.getUniqueId()).thenReturn(id);
        var api = mock(EssentialsApi.class);
        var currency = mock(EssentialsApi.Currency.class);
        when(plugin.getEssentialsApi()).thenReturn(api);
        when(api.currency("gems")).thenReturn(currency);
        assertFalse(new OreoCurrencyCondition(plugin, "gems", -1).takeAsync(player, Runnable::run).join());
        assertFalse(new OreoCurrencyCondition(plugin, "missing", 1).checkAsync(player, Runnable::run).join());
        when(currency.balance(id)).thenReturn(CompletableFuture.failedFuture(new IllegalStateException("storage failed")));
        assertFalse(new OreoCurrencyCondition(plugin, "gems", 1).checkAsync(player, Runnable::run).join());
        verify(currency, never()).withdraw(any(), anyDouble());
    }

    @Test
    void warpPermissionAndProximityUseThePublicBridge() {
        var plugin = mock(SmartMenus.class);
        var player = mock(Player.class);
        var api = mock(EssentialsApi.class);
        var warps = mock(EssentialsApi.Warps.class);
        var world = mock(World.class);
        when(plugin.getEssentialsApi()).thenReturn(api);
        when(api.warps()).thenReturn(warps);
        when(warps.getWarp("spawn")).thenReturn(new Location(world, 10, 64, 20));
        when(player.getLocation()).thenReturn(new Location(world, 13, 100, 24));
        assertTrue(new OreoWarpsCondition(plugin, "spawn", true, false).check(player));
        assertFalse(new OreoWarpsCondition(plugin, "spawn", true, true).check(player));
        when(warps.canUse(player, "spawn")).thenReturn(true);
        assertTrue(new OreoWarpsCondition(plugin, "spawn", true, true).check(player));
        assertTrue(new OreoWarpsLocationCondition(plugin, "spawn", 5).check(player));
        assertFalse(new OreoWarpsLocationCondition(plugin, "spawn", 4).check(player));
        when(api.warps()).thenReturn(null);
        assertFalse(new OreoWarpsCondition(plugin, "spawn").check(player));
    }

    @Test
    void groupedCurrencyConditionWaitsForAsyncRead() {
        var plugin = mock(SmartMenus.class);
        var player = mock(Player.class);
        var api = mock(EssentialsApi.class);
        var currency = mock(EssentialsApi.Currency.class);
        UUID id = UUID.randomUUID();
        when(player.getUniqueId()).thenReturn(id);
        when(plugin.getEssentialsApi()).thenReturn(api);
        when(api.currency("gems")).thenReturn(currency);
        var balance = new CompletableFuture<Double>();
        when(currency.balance(id)).thenReturn(balance);
        var group = new CompositeCondition(List.of(new OreoCurrencyCondition(plugin, "gems", 10)), false, 1);
        assertTrue(group.requiresAsync());
        var result = group.checkAsync(player, Runnable::run);
        assertFalse(result.isDone());
        balance.complete(20.0);
        assertTrue(result.join());
    }
}
