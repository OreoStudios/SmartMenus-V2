package com.oreo.modulith.inventory;

import com.oreo.gui.BottomInventoryService;
import com.oreo.gui.GuiInventoryProvider;
import com.oreo.modulith.packets.api.PacketRendererApi;
import com.oreo.modulith.scripting.api.ScriptingApi;
import com.oreo.script.SmartMenusScriptEngine;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;

@PluginModule(value = "inventory", dependencies = {
        "core", "storage", "actions", "integrations", "packets::renderer",
        "scripting::engine", "animations", "pagination", "dialogs"
})
public final class InventoryModule implements MinecraftModule {
    private final InventoryParameters parameters;
    private final PacketRendererApi packets;
    private final ScriptingApi scripting;

    public InventoryModule(InventoryParameters parameters, PacketRendererApi packets, ScriptingApi scripting) {
        this.parameters = parameters;
        this.packets = packets;
        this.scripting = scripting;
    }

    @Override public void enable(ModuleContext context) {
        context.lifecycle().onClose(() -> InventoryResources.stop(parameters));
        parameters.scripting().accept(SmartMenusScriptEngine.fromModule(scripting));
        BottomInventoryService.init(parameters.plugin(), packets.renderer().orElse(null));
        GuiInventoryProvider.initKeys(parameters.plugin());
        InventoryResources.start(parameters, context);
    }
}
