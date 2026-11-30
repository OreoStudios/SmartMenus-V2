package com.oreo.modulith.commands.api;

import dev.oreo.modulith.core.ModuleApi;

@ModuleApi("registry")
public interface CommandRegistryApi {
    void registerAll();
    void unregisterAll();
    default void refresh() { unregisterAll(); registerAll(); }
}
