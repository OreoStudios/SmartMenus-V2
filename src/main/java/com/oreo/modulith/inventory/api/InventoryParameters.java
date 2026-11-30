package com.oreo.modulith.inventory.api;

import com.oreo.SmartMenus;
import com.oreo.modulith.inventory.infra.config.GuiRegistry;
import com.oreo.modulith.inventory.infra.config.PatternRegistry;
import com.oreo.modulith.inventory.application.items.ItemLevelManager;
import com.oreo.modulith.scripting.api.compat.SmartMenusScriptEngine;
import fr.minuskube.inv.InventoryManager;
import java.util.function.Consumer;

/** Compatibility bridges for the public SmartMenus accessors during package extraction. */
public record InventoryParameters(
        SmartMenus plugin,
        Consumer<InventoryManager> inventory,
        Consumer<PatternRegistry> patterns,
        Consumer<GuiRegistry> registry,
        Consumer<ItemLevelManager> levels,
        Consumer<SmartMenusScriptEngine> scripting,
        Consumer<InventoryApi> service
) {}
