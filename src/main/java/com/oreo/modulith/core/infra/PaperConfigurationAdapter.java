package com.oreo.modulith.core.infra;

import com.oreo.SmartMenus;
import com.oreo.modulith.core.api.util.MessageManager;
import java.nio.file.Path;

public final class PaperConfigurationAdapter {
    private final SmartMenus plugin;
    public PaperConfigurationAdapter(SmartMenus plugin) { this.plugin = plugin; }
    public MessageManager initialize() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        plugin.saveResource("lang.yml", false);
        return new MessageManager(plugin);
    }
    public boolean regenerateDefaultGuis() {
        return plugin.getConfig().getBoolean("regenerate-default-guis", true);
    }
    public Path dataDirectory() { return plugin.getDataFolder().toPath(); }
    public void copyResource(String path) { plugin.saveResource(path, true); }
}
