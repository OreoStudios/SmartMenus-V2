package com.oreo.modulith.packets.infra.rendering;

import com.oreo.SmartMenus;
import com.oreo.modulith.inventory.api.rendering.BottomInventoryRenderer;
import org.bukkit.Bukkit;

/** Resolve the optional PacketEvents implementation only when its plugin exists. */
public final class PacketRendererDiscovery {
    private PacketRendererDiscovery() {}

    public static BottomInventoryRenderer discover(SmartMenus plugin) {
        if (Bukkit.getPluginManager().getPlugin("packetevents") == null) {
            plugin.getLogger().info("PacketEvents not detected — packet inventory rendering unavailable.");
            return null;
        }
        try {
            BottomInventoryRenderer renderer = (BottomInventoryRenderer) Class
                    .forName("com.oreo.modulith.packets.infra.rendering.PacketEventsBottomInventoryRenderer")
                    .getDeclaredConstructor().newInstance();
            plugin.getLogger().info("PacketEvents detected — packet inventory rendering available.");
            return renderer;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            plugin.getLogger().warning("PacketEvents found but renderer failed to initialize: " + e.getMessage());
            return null;
        }
    }
}
