package com.oreo.modulith.pagination.api;

import java.util.Objects;
import java.util.function.Consumer;

public record PaginationParameters(Consumer<PaginationApi> bridge, Consumer<DynamicSources> dynamicBridge) {
    public PaginationParameters {
        Objects.requireNonNull(bridge);
        Objects.requireNonNull(dynamicBridge);
    }
    public PaginationParameters(Consumer<PaginationApi> bridge) { this(bridge, ignored -> {}); }
}
