package com.oreo.modulith.pagination.api;

import com.oreo.modulith.pagination.api.model.DynamicSource;
import dev.oreo.modulith.core.ModuleApi;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import java.util.Map;

@ModuleApi("sources")
public interface DynamicSources {
    List<Map<String, Object>> generate(DynamicSource source, Player viewer, Player owner);
    ItemStack resolveSpecialItem(String templateMaterial, Map<String, Object> element);
}
