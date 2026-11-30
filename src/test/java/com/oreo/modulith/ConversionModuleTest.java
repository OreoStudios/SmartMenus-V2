package com.oreo.modulith;

import com.oreo.SmartMenus;
import com.oreo.modulith.converters.ConvertersModule;
import com.oreo.modulith.converters.api.ConversionApi;
import dev.oreo.modulith.core.ModuleRuntime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConversionModuleTest {
    @TempDir Path directory;

    @Test void converterServiceIsBoundAndReleasedWithModule() {
        SmartMenus plugin = mock(SmartMenus.class);
        when(plugin.getDataFolder()).thenReturn(directory.toFile());
        AtomicReference<ConversionApi> service = new AtomicReference<>();
        ModuleRuntime runtime = ModuleRuntime.builder()
                .functor(ConvertersModule.class,
                        new ConvertersModule.Parameters(plugin, service::set),
                        (parameters, context) -> new ConvertersModule(parameters))
                .start();
        try {
            assertNotNull(service.get());
            assertTrue(Files.isDirectory(directory.resolve("converter/deluxemenus")));
            assertTrue(Files.isDirectory(directory.resolve("converter/commandpanel")));
            assertTrue(Files.isDirectory(directory.resolve("converter/zmenus")));
            assertTrue(Files.isDirectory(directory.resolve("guis/converted")));
            assertThrows(IOException.class, () -> service.get().convert("unknown",
                    directory.resolve("input.yml").toFile(), directory.toFile()));
        } finally {
            runtime.close();
        }
        assertNull(service.get());
    }
}
