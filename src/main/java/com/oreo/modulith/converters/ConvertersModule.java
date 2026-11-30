package com.oreo.modulith.converters;

import com.oreo.SmartMenus;
import dev.oreo.modulith.core.MinecraftModule;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.core.PluginModule;
import java.io.IOException;
import java.nio.file.Files;

@PluginModule("converters")
public final class ConvertersModule implements MinecraftModule {
    private final SmartMenus plugin;

    public ConvertersModule(SmartMenus plugin) {
        this.plugin = plugin;
    }

    @Override public void enable(ModuleContext context) throws IOException {
        for (String directory : new String[] {
                "converter/commandpanel", "converter/deluxemenus",
                "converter/zmenus", "guis/converted"}) {
            Files.createDirectories(plugin.getDataFolder().toPath().resolve(directory));
        }
    }
}
