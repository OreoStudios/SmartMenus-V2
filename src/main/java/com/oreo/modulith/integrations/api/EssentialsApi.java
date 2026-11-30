package com.oreo.modulith.integrations.api;

import dev.oreo.modulith.core.ModuleApi;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** Optional, version-independent bridge. All currency operations are asynchronous. */
@ModuleApi("essentials")
public interface EssentialsApi {
    Currency currency(String id);
    Warps warps();

    @ModuleApi("essentials")
    interface Currency {
        String name();
        String format(double amount);
        CompletableFuture<Double> balance(UUID player);
        CompletableFuture<Boolean> withdraw(UUID player, double amount);
    }

    @ModuleApi("essentials")
    interface Warps {
        Location getWarp(String name);
        boolean canUse(Player player, String name);
        /** The new public API does not expose a permission node. */
        default String getWarpPermission(String name) { return null; }
    }
}
