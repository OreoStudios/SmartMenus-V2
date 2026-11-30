package com.oreo.modulith.inventory.lifecycle;

import com.oreo.modulith.inventory.infra.rendering.BottomInventoryService;
import com.oreo.modulith.inventory.infra.rendering.GuiInventoryProvider;
import com.oreo.modulith.inventory.api.sessions.NavigationManager;
import com.oreo.modulith.inventory.api.sessions.ArgManager;
import com.oreo.modulith.inventory.api.sessions.ChatInputManager;
import com.oreo.modulith.inventory.api.MenuSessionApi;
import com.oreo.modulith.inventory.api.MenuSessionFactory;
import com.oreo.modulith.core.api.CoreConfigurationApi;
import com.oreo.modulith.inventory.api.InventoryApi;
import com.oreo.modulith.inventory.api.InventoryParameters;
import com.oreo.modulith.inventory.infra.InventoryResources;
import com.oreo.modulith.packets.api.PacketRendererApi;
import com.oreo.modulith.scripting.api.ScriptingApi;
import com.oreo.modulith.scripting.api.compat.SmartMenusScriptEngine;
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
        MenuSessionApi sessions = MenuSessionFactory.create();
        context.lifecycle().onClose(() -> {
            sessions.clear();
            NavigationManager.bind(null);
            ArgManager.bind(null);
            ChatInputManager.bind(null);
        });
        context.services().publish(MenuSessionApi.class, sessions);
        NavigationManager.bind(sessions.navigation());
        ArgManager.bind(sessions.arguments());
        ChatInputManager.bind(sessions.chatInputs());
        context.lifecycle().onClose(() -> InventoryResources.stop(parameters));
        parameters.scripting().accept(SmartMenusScriptEngine.fromModule(scripting));
        BottomInventoryService.init(parameters.plugin(), packets.renderer().orElse(null));
        GuiInventoryProvider.initKeys(parameters.plugin());
        InventoryApi service = InventoryResources.start(parameters, context, config);
        context.services().publish(InventoryApi.class, service);
        parameters.service().accept(service);
    }
}
