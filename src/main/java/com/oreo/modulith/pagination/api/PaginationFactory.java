package com.oreo.modulith.pagination.api;

import com.oreo.modulith.pagination.application.PaginationService;
import dev.oreo.modulith.core.ModuleApi;

@ModuleApi("pages")
public final class PaginationFactory {
    private PaginationFactory() {}
    public static PaginationApi create() { return new PaginationService(); }
}
