package com.oreo.modulith.editor;

import com.oreo.SmartMenus;
import com.oreo.editor.EditorChatListener;
import com.oreo.editor.EditorListener;
import com.oreo.editor.EditorManager;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;
import org.bukkit.event.HandlerList;

import java.util.function.Consumer;

@PluginModule(value = "editor", dependencies = "legacy-menus")
public final class EditorModule implements MinecraftModule {
    public record Parameters(SmartMenus plugin, Consumer<EditorManager> bridge) {}
    private final Parameters parameters;

    public EditorModule(Parameters parameters) {
        this.parameters = parameters;
    }

    @Override public void enable(ModuleContext context) {
        SmartMenus plugin = parameters.plugin();
        EditorManager manager = new EditorManager(plugin);
        EditorListener inventory = new EditorListener(plugin, manager);
        EditorChatListener chat = new EditorChatListener(plugin, manager);
        context.lifecycle().onClose(() -> parameters.bridge().accept(null));
        context.lifecycle().onClose(manager::clearSessions);
        context.lifecycle().onClose(() -> HandlerList.unregisterAll(inventory));
        context.lifecycle().onClose(() -> HandlerList.unregisterAll(chat));
        plugin.getServer().getPluginManager().registerEvents(inventory, plugin);
        plugin.getServer().getPluginManager().registerEvents(chat, plugin);
        parameters.bridge().accept(manager);
    }
}
