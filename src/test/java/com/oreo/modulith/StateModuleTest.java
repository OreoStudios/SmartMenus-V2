package com.oreo.modulith;

import com.oreo.modulith.animations.api.AnimationParameters;
import com.oreo.modulith.animations.api.AnimationSessions;
import com.oreo.modulith.animations.lifecycle.AnimationsModule;
import com.oreo.modulith.pagination.api.PaginationApi;
import com.oreo.modulith.pagination.api.PaginationParameters;
import com.oreo.modulith.pagination.lifecycle.PaginationModule;
import dev.oreo.modulith.core.ModuleRuntime;
import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class StateModuleTest {
    @Test
    void animationSessionsAreIndependentAndClearedOnStop() {
        AtomicReference<AnimationSessions> bridge = new AtomicReference<>();
        ModuleRuntime runtime = ModuleRuntime.builder()
                .functor(AnimationsModule.class, new AnimationParameters(bridge::set),
                        (params, ctx) -> new AnimationsModule(params))
                .start();
        AnimationSessions service = bridge.get();
        UUID first = UUID.randomUUID(), second = UUID.randomUUID();
        try {
            var a = service.open(first, Map.of());
            var b = service.open(second, Map.of());
            assertNotSame(a, b);
            assertSame(a, service.get(first));
            assertSame(b, service.get(second));
            service.close(first);
            assertNull(service.get(first));
            assertSame(b, service.get(second));
        } finally {
            runtime.close();
        }
        assertNull(bridge.get());
        assertNull(service.get(second));
    }

    @Test
    void paginationSeparatesViewersAndMenusAndClearsOnStop() {
        AtomicReference<PaginationApi> bridge = new AtomicReference<>();
        ModuleRuntime runtime = ModuleRuntime.builder()
                .functor(PaginationModule.class, new PaginationParameters(bridge::set),
                        (params, ctx) -> new PaginationModule(params))
                .start();
        PaginationApi service = bridge.get();
        UUID first = UUID.randomUUID(), second = UUID.randomUUID();
        try {
            assertEquals(0, service.getPage(first, "shop"));
            service.setPage(first, "shop", 3);
            service.setPage(first, "warps", 7);
            service.setPage(second, "shop", 9);
            assertEquals(3, service.getPage(first, "shop"));
            assertEquals(7, service.getPage(first, "warps"));
            assertEquals(9, service.getPage(second, "shop"));
            service.setPage(first, "shop", -5);
            assertEquals(0, service.getPage(first, "shop"));
            service.resetPage(first, "warps");
            assertEquals(0, service.getPage(first, "warps"));
            service.clearPlayer(first);
            assertEquals(9, service.getPage(second, "shop"));
        } finally {
            runtime.close();
        }
        assertNull(bridge.get());
        assertEquals(0, service.getPage(second, "shop"));
    }
}
