package com.oreo.modulith.converters.application;

import com.oreo.modulith.converters.api.ConversionApi;
import com.oreo.modulith.converters.domain.ConversionFormat;
import com.oreo.modulith.converters.infra.YamlConversionAdapter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConversionService implements ConversionApi {
    private final Path dataDirectory;
    private final YamlConversionAdapter adapter;

    public ConversionService(Path dataDirectory, YamlConversionAdapter adapter) {
        this.dataDirectory = dataDirectory;
        this.adapter = adapter;
    }
    public void prepareDirectories() throws IOException {
        for (var format : ConversionFormat.values()) {
            Files.createDirectories(dataDirectory.resolve("converter").resolve(format.folder()));
        }
        Files.createDirectories(dataDirectory.resolve("guis/converted"));
    }
    @Override public File convert(String type, File input, File outputDirectory) throws IOException {
        return adapter.convert(ConversionFormat.parse(type), input, outputDirectory);
    }
}
