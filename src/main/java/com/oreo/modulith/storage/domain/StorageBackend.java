package com.oreo.modulith.storage.domain;

import java.util.Locale;

public enum StorageBackend {
    YAML, REDIS, PDC;
    public static StorageBackend parse(String value) {
        if (value == null) return YAML;
        try {
            return valueOf(value.toUpperCase(Locale.ENGLISH));
        } catch (IllegalArgumentException unknown) {
            return YAML;
        }
    }
}
