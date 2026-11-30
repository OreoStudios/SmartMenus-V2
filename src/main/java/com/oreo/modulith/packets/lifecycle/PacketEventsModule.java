package com.oreo.modulith.packets.lifecycle;

import com.oreo.modulith.packets.api.PacketParameters;
import com.oreo.modulith.packets.api.PacketRendererApi;
import com.oreo.modulith.packets.infra.PacketEventsAdapter;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("packets")
public final class PacketEventsModule implements MinecraftModule {
    private final PacketParameters parameters;
    public PacketEventsModule(PacketParameters parameters) { this.parameters = parameters; }
    @Override public void enable(ModuleContext context) {
        var renderer = new PacketEventsAdapter().discover(parameters.plugin());
        context.services().publish(PacketRendererApi.class, () -> renderer);
    }
}
