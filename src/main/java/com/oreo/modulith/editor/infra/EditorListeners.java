package com.oreo.modulith.editor.infra;

import com.oreo.SmartMenus;
import com.oreo.modulith.editor.infra.bukkit.EditorChatListener;
import com.oreo.modulith.editor.infra.bukkit.EditorListener;
import com.oreo.modulith.editor.infra.bukkit.EditorManager;
import dev.oreo.modulith.core.LifecycleScope;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

public final class EditorListeners {
    private EditorListeners() {}
    public static void register(SmartMenus plugin, EditorManager manager, LifecycleScope scope) {
        for (Listener listener : new Listener[] {new EditorListener(plugin, manager), new EditorChatListener(plugin, manager)}) {
            scope.onClose(() -> HandlerList.unregisterAll(listener));
            plugin.getServer().getPluginManager().registerEvents(listener, plugin);
        }
    }
}
