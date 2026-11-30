package com.oreo.modulith.bedrock.infra;

import com.oreo.SmartMenus;
import com.oreo.modulith.bedrock.api.BedrockIdentity;
import com.oreo.modulith.bedrock.domain.FloodgateIdentity;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.logging.Logger;

public final class FloodgateDetector implements BedrockIdentity {
    private final Logger log;
    private final boolean enabled;
    public FloodgateDetector(SmartMenus plugin) {
        log = plugin.getLogger();
        boolean detected = false;
        if (Bukkit.getPluginManager().getPlugin("floodgate") != null) {
            try {
                Class.forName("org.geysermc.floodgate.api.FloodgateApi");
                detected = true;
                log.info("[SmartMenus] Floodgate detected — using FloodgateApi for Bedrock detection.");
            } catch (ClassNotFoundException | LinkageError failure) {
                log.warning("[SmartMenus] floodgate API not available; falling back to UUID-prefix detection.");
            }
        }
        enabled = detected;
        log.info("[SmartMenus] Bedrock support active — forms sent via Paper Dialog API (Geyser translates automatically).");
    }
    @Override public boolean isBedrockPlayer(Player player) {
        if (enabled) {
            try {
                return org.geysermc.floodgate.api.FloodgateApi.getInstance().isFloodgatePlayer(player.getUniqueId());
            } catch (RuntimeException | LinkageError failure) {
                log.warning("[SmartMenus] FloodgateApi check failed for " + player.getName() + ": " + failure.getMessage());
            }
        }
        return FloodgateIdentity.matches(player.getUniqueId());
    }
    @Override public boolean isFloodgateEnabled() { return enabled; }
}
