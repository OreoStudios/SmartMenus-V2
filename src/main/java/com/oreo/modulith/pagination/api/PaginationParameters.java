package com.oreo.modulith.pagination.api;

import java.util.Objects;
import java.util.function.Consumer;

public record PaginationParameters(Consumer<PaginationApi> bridge) {
    public PaginationParameters { Objects.requireNonNull(bridge); }
}
