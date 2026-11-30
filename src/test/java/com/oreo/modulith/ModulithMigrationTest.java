package com.oreo.modulith;

import com.oreo.SmartMenus;
import com.oreo.modulith.legacy.lifecycle.LegacyMenusModule;
import com.oreo.modulith.legacy.lifecycle.LegacyParameters;
import com.oreo.modulith.scripting.lifecycle.ScriptingModule;
import com.oreo.modulith.scripting.api.ScriptingParameters;
import com.oreo.modulith.scripting.api.ScriptingApi;
import com.oreo.modulith.scripting.domain.SimpleExpression;
import com.oreo.modulith.scripting.api.compat.SmartMenusScriptEngine;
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
    void pureDomainFallbackPreservesExistingComparisonBehavior() {
        assertTrue(SimpleExpression.evaluate("10 >= 5"));
        assertFalse(SimpleExpression.evaluate("10 < 5"));
        assertTrue(SimpleExpression.evaluate("VIP == vip"));
        assertFalse(SimpleExpression.evaluate("false"));
    }

    @Test
    void functorParametersAreImmutableAndValidateEngineNames() {
        SmartMenus plugin = mock(SmartMenus.class);
        List<String> names = new ArrayList<>(List.of("nashorn"));
        ScriptingParameters parameters = new ScriptingParameters(plugin, names);
        names.clear();
        assertEquals(List.of("nashorn"), parameters.engineNames());
        assertThrows(IllegalArgumentException.class, () -> new ScriptingParameters(plugin, List.of()));
    }

    @Test
    void startsScriptingBeforeLegacyAndClosesLegacyExactlyOnce() {
        SmartMenus plugin = mock(SmartMenus.class);
        List<String> events = new ArrayList<>();
        AtomicReference<SmartMenusScriptEngine> engine = new AtomicReference<>();
        ModuleRuntime runtime = ModuleRuntime.builder()
                .functor(LegacyMenusModule.class, new LegacyParameters(value -> {
                            engine.set(value);
                            events.add("start");
                        }, () -> events.add("stop")), (p, ctx) -> new LegacyMenusModule(p, ctx.services().require(ScriptingApi.class)))
                .functor(ScriptingModule.class, ScriptingParameters.defaults(plugin), (p, ctx) -> new ScriptingModule(p))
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
                .functor(ScriptingModule.class, ScriptingParameters.defaults(plugin), (p, ctx) -> new ScriptingModule(p))
                .functor(LegacyMenusModule.class, new LegacyParameters(engine -> {
                            events.add("start");
                            throw new IllegalStateException("simulated startup failure");
                        }, () -> events.add("stop")), (p, ctx) -> new LegacyMenusModule(p, ctx.services().require(ScriptingApi.class)))
                .start());
        assertEquals(List.of("start", "stop"), events);
    }
}
