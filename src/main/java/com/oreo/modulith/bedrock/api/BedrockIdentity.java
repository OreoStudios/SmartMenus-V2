package com.oreo.modulith.bedrock.api;

import dev.oreo.modulith.core.ModuleApi;
import org.bukkit.entity.Player;

@ModuleApi("identity")
public interface BedrockIdentity {
    boolean isBedrockPlayer(Player player);
    boolean isFloodgateEnabled();
}
