package com.oreo.modulith;

import com.oreo.SmartMenus;
import com.oreo.modulith.legacy.LegacyMenusModule;
import com.oreo.modulith.scripting.ScriptingModule;
import com.oreo.script.SmartMenusScriptEngine;
import dev.oreo.modulith.core.ModuleRuntime;
import dev.oreo.modulith.core.ModulithException;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class ModulithMigrationTest {
    @Test
    void startsScriptingBeforeLegacyAndClosesLegacyExactlyOnce() {
        SmartMenus plugin = mock(SmartMenus.class);
        List<String> events = new ArrayList<>();
        AtomicReference<SmartMenusScriptEngine> engine = new AtomicReference<>();
        ModuleRuntime runtime = ModuleRuntime.builder()
                .functor(LegacyMenusModule.class, plugin, (p, ctx) ->
                        new LegacyMenusModule(value -> {
                            engine.set(value);
                            events.add("start");
                        }, () -> events.add("stop")))
                .functor(ScriptingModule.class, plugin, (p, ctx) -> new ScriptingModule(p))
                .start();
        try {
            assertNotNull(engine.get());
            assertEquals(List.of("start"), events);
        } finally {
            runtime.close();
        }
        runtime.close();
        assertEquals(List.of("start", "stop"), events);
    }

    @Test
    void partiallyStartedLegacyRunsCleanupOnFailure() {
        SmartMenus plugin = mock(SmartMenus.class);
        List<String> events = new ArrayList<>();
        assertThrows(ModulithException.class, () -> ModuleRuntime.builder()
                .functor(ScriptingModule.class, plugin, (p, ctx) -> new ScriptingModule(p))
                .functor(LegacyMenusModule.class, plugin, (p, ctx) ->
                        new LegacyMenusModule(engine -> {
                            events.add("start");
                            throw new IllegalStateException("simulated startup failure");
                        }, () -> events.add("stop")))
                .start());
        assertEquals(List.of("start", "stop"), events);
    }
}
