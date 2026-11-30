package com.oreo.modulith.actions.domain;

import java.util.Locale;
import java.util.Objects;

public record CustomTypeName(String value) {
    public CustomTypeName {
        value = Objects.requireNonNull(value).toUpperCase(Locale.ROOT);
    }
}
