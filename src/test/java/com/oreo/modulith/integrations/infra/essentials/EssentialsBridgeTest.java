package com.oreo.modulith.integrations.infra.essentials;

import fr.elias.oessentials.api.*;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.*;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EssentialsBridgeTest {
    @Test
    void publicServiceProvidesCurrencyAndWarpsWithoutVault() {
        var owner = mock(Plugin.class);
        var plugins = mock(PluginManager.class);
        var services = mock(ServicesManager.class);
        var api = mock(OEssentialsAPI.class);
        var currency = mock(ICurrencyAPI.class);
        var warps = mock(IWarpsAPI.class);
        var player = mock(Player.class);
        UUID id = UUID.randomUUID();
        Location location = new Location(null, 10, 64, 20);
        CompletableFuture<Double> balance = new CompletableFuture<>();
        CompletableFuture<Boolean> withdrawal = new CompletableFuture<>();
        when(plugins.getPlugin("OEssentials")).thenReturn(owner);
        when(owner.isEnabled()).thenReturn(true);
        when(services.getRegistration(OEssentialsAPI.class)).thenReturn(
                new RegisteredServiceProvider<>(OEssentialsAPI.class, api, ServicePriority.Normal, owner));
        when(api.currency("gems")).thenReturn(currency);
        when(api.warps()).thenReturn(warps);
        when(currency.getName()).thenReturn("Gems");
        when(currency.format(5)).thenReturn("5 Gems");
        when(currency.getBalance(id)).thenReturn(balance);
        when(currency.withdraw(id, 5)).thenReturn(withdrawal);
        when(warps.getWarp("spawn")).thenReturn(location);
        when(warps.canUse(player, "spawn")).thenReturn(true);

        try (var bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getPluginManager).thenReturn(plugins);
            bukkit.when(Bukkit::getServicesManager).thenReturn(services);
            var bridge = new EssentialsBridge();
            assertEquals("OEssentials", bridge.providerName());
            var c = bridge.currency("gems");
            assertNotNull(c);
            assertEquals("Gems", c.name());
            assertEquals("5 Gems", c.format(5));
            assertSame(balance, c.balance(id));
            assertSame(withdrawal, c.withdraw(id, 5));
            assertFalse(balance.isDone());
            assertFalse(withdrawal.isDone());
            assertFalse(c.withdraw(id, Double.NaN).join());
            assertNull(bridge.currency("unknown"));
            assertEquals(location, bridge.warps().getWarp("spawn"));
            assertTrue(bridge.warps().canUse(player, "spawn"));
            assertNull(bridge.warps().getWarpPermission("spawn"));
            when(api.warps()).thenReturn(null);
            assertNull(bridge.warps());
            when(owner.isEnabled()).thenReturn(false);
            assertNull(bridge.currency("gems"));
            assertTrue(c.balance(id).isCompletedExceptionally());
        }
    }

    @Test
    void noPluginOrNoRegistrationFailsClosed() {
        var plugins = mock(PluginManager.class);
        var services = mock(ServicesManager.class);
        try (var bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getPluginManager).thenReturn(plugins);
            bukkit.when(Bukkit::getServicesManager).thenReturn(services);
            var bridge = new EssentialsBridge();
            assertNull(bridge.currency("gems"));
            assertNull(bridge.warps());
            var owner = mock(Plugin.class);
            when(owner.isEnabled()).thenReturn(true);
            when(plugins.getPlugin("OEssentials")).thenReturn(owner);
            assertNull(bridge.currency("gems"));
            assertNull(bridge.warps());
        }
    }
}
