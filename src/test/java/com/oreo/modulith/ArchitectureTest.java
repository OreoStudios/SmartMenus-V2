package com.oreo.modulith;

import dev.oreo.modulith.core.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ArchitectureTest {
    @Test
    void productionModulesDeclareValidLayeredDependencyGraph() {
        Map<String,String> types = Map.ofEntries(
            Map.entry("core", "CoreModule"), Map.entry("storage", "StorageModule"),
            Map.entry("scripting", "ScriptingModule"), Map.entry("converters", "ConvertersModule"),
            Map.entry("editor", "EditorModule"), Map.entry("bedrock", "BedrockModule"),
            Map.entry("animations", "AnimationsModule"), Map.entry("pagination", "PaginationModule"),
            Map.entry("actions", "ActionsModule"), Map.entry("integrations", "IntegrationsModule"),
            Map.entry("packets", "PacketEventsModule"), Map.entry("dialogs", "DialogsModule"),
            Map.entry("inventory", "InventoryModule"), Map.entry("commands", "CommandsModule"));
        List<ModuleDescriptor> descriptors = new ArrayList<>();
        types.forEach((id, simpleName) -> {
            String root = "com.oreo.modulith." + id;
            try {
                var type = Class.forName(root + ".lifecycle." + simpleName).asSubclass(MinecraftModule.class);
                var plugin = type.getAnnotation(PluginModule.class);
                assertNotNull(plugin, root);
                assertEquals(id, plugin.value());
                var declaration = ModuleBoundary.declaration(type).orElseThrow();
                assertEquals(root, declaration.packageName());
                var boundary = declaration.annotation();
                assertEquals(id, boundary.id());
                var dependencies = new LinkedHashSet<>(List.of(plugin.dependencies()));
                dependencies.addAll(List.of(boundary.allowedDependencies()));
                var after = new LinkedHashSet<>(List.of(plugin.after()));
                after.addAll(List.of(boundary.after()));
                var uses = new LinkedHashSet<>(List.of(plugin.uses()));
                uses.addAll(List.of(boundary.uses()));
                descriptors.add(new ModuleDescriptor(id, List.copyOf(dependencies), type,
                        plugin.configuration() || boundary.configuration(),
                        plugin.optional() || boundary.optional(), List.copyOf(after), List.copyOf(uses)));
            } catch (ClassNotFoundException e) {
                fail("Missing production module: " + root, e);
            }
        });
        var graph = ModuleCatalog.of(descriptors);
        var order = graph.modules().stream().map(ModuleDescriptor::id).toList();
        assertEquals(14, order.size());
        for (var module : graph.modules()) {
            for (String dependency : module.dependencyModules()) {
                assertTrue(order.indexOf(dependency) < order.indexOf(module.id()), dependency + " before " + module.id());
            }
        }
        assertFalse(order.contains("legacy-menus"));
    }
}
