package com.oreo.modulith.packets.infra;

import com.oreo.SmartMenus;
import com.oreo.gui.BottomInventoryRenderer;
import com.oreo.gui.bottom.PacketRendererDiscovery;
import java.util.Optional;

/** Optional plugin discovery is isolated from inventory consumers. */
public final class PacketEventsAdapter {
    public Optional<BottomInventoryRenderer> discover(SmartMenus plugin) {
        return Optional.ofNullable(PacketRendererDiscovery.discover(plugin));
    }
}
