package com.oreo.modulith.packets.api;

import com.oreo.gui.BottomInventoryRenderer;
import dev.oreo.modulith.core.ModuleApi;
import java.util.Optional;

@ModuleApi("renderer")
public interface PacketRendererApi {
    Optional<BottomInventoryRenderer> renderer();
}
