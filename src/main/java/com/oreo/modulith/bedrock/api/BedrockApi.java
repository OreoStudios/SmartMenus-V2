package com.oreo.modulith.bedrock.api;

import com.oreo.gui.GuiDefinition;
import dev.oreo.modulith.core.ModuleApi;
import org.bukkit.entity.Player;

@ModuleApi("forms")
public interface BedrockApi {
    boolean isBedrockPlayer(Player player);
    boolean openForBedrock(Player player, GuiDefinition definition);
    boolean autoConvertForBedrock(Player player, GuiDefinition definition);
    boolean isFloodgateEnabled();
}
