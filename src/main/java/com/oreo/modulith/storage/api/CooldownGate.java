package com.oreo.modulith.storage.api;

import com.oreo.modulith.storage.api.model.CooldownConfig;
import dev.oreo.modulith.core.ModuleApi;
import org.bukkit.entity.Player;

/** Public cooldown admission contract for menu consumers. */
@ModuleApi("gate")
public interface CooldownGate {
    boolean tryUse(Player player, CooldownConfig config);
}
