package com.oreo.modulith.pagination.api;

import com.oreo.modulith.pagination.infra.PaperDynamicSources;
import dev.oreo.modulith.core.ModuleApi;

@ModuleApi("sources")
public final class DynamicSourceFactory {
    private DynamicSourceFactory() {}
    public static DynamicSources create() { return new PaperDynamicSources(); }
}
