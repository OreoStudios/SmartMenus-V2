package com.oreo.modulith.actions.api;

import com.oreo.modulith.actions.application.ActionRegistryService;
import dev.oreo.modulith.core.ModuleApi;

@ModuleApi("types")
public final class ActionRegistryFactory {
    private ActionRegistryFactory() {}
    public static ActionRegistryApi create() { return new ActionRegistryService(); }
}
