package com.oreo.modulith.packets.infra;

import com.oreo.SmartMenus;
import com.oreo.modulith.inventory.api.rendering.BottomInventoryRenderer;
import com.oreo.modulith.packets.infra.rendering.PacketRendererDiscovery;
import java.util.Optional;

/** Optional plugin discovery is isolated from inventory consumers. */
public final class PacketEventsAdapter {
    public Optional<BottomInventoryRenderer> discover(SmartMenus plugin) {
        return Optional.ofNullable(PacketRendererDiscovery.discover(plugin));
    }
}
