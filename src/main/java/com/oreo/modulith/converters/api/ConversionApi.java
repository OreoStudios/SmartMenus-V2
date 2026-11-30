package com.oreo.modulith.converters.api;

import dev.oreo.modulith.core.ModuleApi;
import java.io.File;
import java.io.IOException;

@ModuleApi("conversion")
public interface ConversionApi {
    File convert(String type, File input, File outputDirectory) throws IOException;
}
