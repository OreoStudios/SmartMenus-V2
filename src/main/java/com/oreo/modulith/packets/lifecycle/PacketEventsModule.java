package com.oreo.modulith.packets.lifecycle;

import com.oreo.SmartMenus;
import com.oreo.gui.bottom.PacketRendererDiscovery;
import com.oreo.modulith.packets.api.PacketRendererApi;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;
import java.util.Optional;

@PluginModule("packets")
public final class PacketEventsModule implements MinecraftModule {
    private final SmartMenus plugin;

    public PacketEventsModule(SmartMenus plugin) {
        this.plugin = plugin;
    }

    @Override public void enable(ModuleContext context) {
        var renderer = Optional.ofNullable(PacketRendererDiscovery.discover(plugin));
        context.services().publish(PacketRendererApi.class, () -> renderer);
    }
}
