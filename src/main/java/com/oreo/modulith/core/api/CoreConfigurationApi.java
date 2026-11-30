package com.oreo.modulith.core.api;

import dev.oreo.modulith.core.ModuleApi;
import java.nio.file.Path;

@ModuleApi("configuration")
public interface CoreConfigurationApi {
    Path dataDirectory();
    boolean regenerateDefaultGuis();
    void reloadMessages();
}
