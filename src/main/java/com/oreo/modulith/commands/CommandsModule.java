package com.oreo.modulith.commands;

import com.oreo.SmartMenus;
import com.oreo.command.SmartMenusCommand;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;
import org.bukkit.event.HandlerList;

@PluginModule(value = "commands", dependencies = {
        "inventory", "editor", "bedrock", "converters", "integrations"
})
public final class CommandsModule implements MinecraftModule {
    public record Parameters(SmartMenus plugin, Runnable start, Runnable stop) {}
    private final Parameters parameters;

    public CommandsModule(Parameters parameters) {
        this.parameters = parameters;
    }

    @Override public void enable(ModuleContext context) {
        SmartMenus plugin = parameters.plugin();
        context.lifecycle().onClose(parameters.stop());
        context.lifecycle().onClose(() -> HandlerList.unregisterAll((org.bukkit.event.Listener) plugin));
        var command = plugin.getCommand("smartmenus");
        if (command != null) {
            var executor = new SmartMenusCommand(plugin);
            context.lifecycle().onClose(() -> {
                command.setExecutor(null);
                command.setTabCompleter(null);
            });
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
        plugin.getServer().getPluginManager().registerEvents(plugin, plugin);
        parameters.start().run();
    }
}
