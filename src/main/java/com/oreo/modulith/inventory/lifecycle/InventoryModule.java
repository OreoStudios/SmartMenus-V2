package com.oreo.modulith.inventory.lifecycle;

import com.oreo.gui.BottomInventoryService;
import com.oreo.gui.GuiInventoryProvider;
import com.oreo.modulith.core.api.CoreConfigurationApi;
import com.oreo.modulith.inventory.api.InventoryApi;
import com.oreo.modulith.inventory.api.InventoryParameters;
import com.oreo.modulith.inventory.infra.InventoryResources;
import com.oreo.modulith.packets.api.PacketRendererApi;
import com.oreo.modulith.scripting.api.ScriptingApi;
import com.oreo.script.SmartMenusScriptEngine;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule("inventory")
public final class InventoryModule implements MinecraftModule {
    private final InventoryParameters parameters;
    private final PacketRendererApi packets;
    private final ScriptingApi scripting;
    private final CoreConfigurationApi config;

    public InventoryModule(InventoryParameters parameters, PacketRendererApi packets,
                           ScriptingApi scripting, CoreConfigurationApi config) {
        this.parameters = parameters;
        this.packets = packets;
        this.scripting = scripting;
        this.config = config;
    }

    @Override public void enable(ModuleContext context) {
        context.lifecycle().onClose(() -> InventoryResources.stop(parameters));
        parameters.scripting().accept(SmartMenusScriptEngine.fromModule(scripting));
        BottomInventoryService.init(parameters.plugin(), packets.renderer().orElse(null));
        GuiInventoryProvider.initKeys(parameters.plugin());
        InventoryApi service = InventoryResources.start(parameters, context, config);
        context.services().publish(InventoryApi.class, service);
        parameters.service().accept(service);
    }
}
