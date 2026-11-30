package com.oreo.modulith.inventory.infra;

import com.oreo.SmartMenus;
import com.oreo.modulith.inventory.infra.config.GuiRegistry;
import com.oreo.modulith.inventory.infra.listeners.NPCInteractListener;
import dev.oreo.modulith.core.ModuleContext;
import dev.oreo.modulith.paper.PaperPlatform;
import java.util.Map;
import org.bukkit.Bukkit;

public final class OptionalNpcListener {
    private OptionalNpcListener() {}
    public static void register(SmartMenus plugin, ModuleContext context, GuiRegistry registry) {
        if (Bukkit.getPluginManager().getPlugin("ModeledNPCs") == null) return;
        try {
            context.platform(PaperPlatform.class).registerListener(context, new NPCInteractListener(plugin));
            long count = registry.getGuiIds().stream().map(registry::getGui)
                    .filter(definition -> definition != null && definition.hasNpcBinding()).count();
            if (count > 0) plugin.getLogger().info(plugin.getMessageManager().getMessage(
                    "loading.npc_listener", Map.of("count", Long.toString(count))));
        } catch (Exception | LinkageError failure) {
            plugin.getLogger().warning(plugin.getMessageManager().getMessage("errors.npc_listener_register_failed",
                    Map.of("error", String.valueOf(failure.getMessage()))));
        }
    }
}
