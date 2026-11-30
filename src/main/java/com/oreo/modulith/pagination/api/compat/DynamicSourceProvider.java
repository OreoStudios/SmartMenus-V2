package com.oreo.modulith.pagination.api.compat;

import com.oreo.modulith.pagination.api.model.DynamicSource;

import com.oreo.modulith.pagination.api.DynamicSourceFactory;
import com.oreo.modulith.pagination.api.DynamicSources;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import java.util.Map;

/** Compatibility facade for the module-owned source adapter. */
public final class DynamicSourceProvider {
    private static volatile DynamicSources sources = DynamicSourceFactory.create();
    private DynamicSourceProvider() {}
    public static void bind(DynamicSources replacement) {
        sources = replacement == null ? DynamicSourceFactory.create() : replacement;
    }
    public static List<Map<String, Object>> generate(DynamicSource source, Player viewer) {
        return generate(source, viewer, viewer);
    }
    public static List<Map<String, Object>> generate(DynamicSource source, Player viewer, Player owner) {
        return sources.generate(source, viewer, owner);
    }
    public static ItemStack resolveSpecialItem(String templateMaterial, Map<String, Object> element) {
        return sources.resolveSpecialItem(templateMaterial, element);
    }
}
