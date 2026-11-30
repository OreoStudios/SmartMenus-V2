package com.oreo.modulith.converters.api;

import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Consumer;

public record ConversionParameters(Path dataDirectory, Consumer<ConversionApi> bridge) {
    public ConversionParameters {
        Objects.requireNonNull(dataDirectory);
        Objects.requireNonNull(bridge);
    }
}
