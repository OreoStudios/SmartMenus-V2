package com.oreo.modulith;

import com.oreo.modulith.dialogs.api.DialogParameters;
import com.oreo.modulith.dialogs.api.DialogSessions;
import com.oreo.modulith.dialogs.lifecycle.DialogsModule;
import dev.oreo.modulith.core.ModuleRuntime;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class DialogSessionModuleTest {
    @Test
    void singleUseAndReplacementAreEnforcedAcrossScheduledCallbacks() {
        AtomicReference<DialogSessions> bridge = new AtomicReference<>();
        ModuleRuntime runtime = ModuleRuntime.builder()
                .functor(DialogsModule.class, new DialogParameters(bridge::set),
                        (params, ctx) -> new DialogsModule(params)).start();
        DialogSessions sessions = bridge.get();
        UUID viewer = UUID.randomUUID(), other = UUID.randomUUID();
        UUID first = UUID.randomUUID(), second = UUID.randomUUID(), third = UUID.randomUUID();
        try {
            sessions.open(viewer, first);
            assertFalse(sessions.claim(other, first));
            assertTrue(sessions.claim(viewer, first));
            assertFalse(sessions.claim(viewer, first));
            sessions.open(viewer, second);
            assertFalse(sessions.complete(viewer, first));
            sessions.discard(viewer, first);
            assertTrue(sessions.claim(viewer, second));
            assertTrue(sessions.complete(viewer, second));
            assertFalse(sessions.complete(viewer, second));
            sessions.open(viewer, third);
            assertTrue(sessions.claim(viewer, third));
            sessions.invalidate(viewer);
            assertFalse(sessions.complete(viewer, third));
            sessions.open(other, first);
        } finally {
            runtime.close();
        }
        assertNull(bridge.get());
        assertFalse(sessions.claim(other, first));
    }
}
