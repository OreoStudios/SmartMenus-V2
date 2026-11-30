package com.oreo.modulith;

import com.oreo.modulith.inventory.api.sessions.ChatInputManager.PendingInput;
import com.oreo.modulith.inventory.application.MenuSessionService;
import com.oreo.modulith.storage.application.CooldownStorageService;
import com.oreo.modulith.commands.domain.CommandNames;
import com.oreo.modulith.storage.api.provider.CooldownProvider;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OwnedServicesTest {
    @Test
    void menuSessionsAreIsolatedAndCleaned() {
        var service = new MenuSessionService();
        var a = UUID.randomUUID();
        var b = UUID.randomUUID();
        service.navigation().push(a, "root");
        service.navigation().push(a, "shop");
        service.navigation().push(b, "warps");
        assertEquals("root", service.navigation().peekFirst(a));
        assertEquals("shop", service.navigation().pop(a));
        assertEquals("warps", service.navigation().peekCurrent(b));
        var input = new HashMap<>(Map.of("target", "Alex"));
        service.arguments().store(a, input);
        input.put("target", "Changed");
        assertEquals("Alex", service.arguments().get(a, "target"));
        assertTrue(service.arguments().all(b).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> service.arguments().all(a).put("x", "y"));
        var oldPrompt = new PendingInput("root", "Enter", "TEXT", "cancel", List.of(), Map.of());
        var newPrompt = new PendingInput("root", "Enter", "TEXT", "cancel", List.of(), Map.of());
        service.chatInputs().await(a, oldPrompt);
        service.chatInputs().await(a, newPrompt);
        assertFalse(service.chatInputs().consume(a, oldPrompt));
        assertTrue(service.chatInputs().consume(a, newPrompt));
        assertFalse(service.chatInputs().consume(a, newPrompt));
        service.chatInputs().await(b, oldPrompt);
        service.clear();
        assertEquals(0, service.navigation().size(a));
        assertEquals(0, service.navigation().size(b));
        assertTrue(service.arguments().all(a).isEmpty());
        assertNull(service.chatInputs().get(b));
    }

    @Test
    void storageOwnsExactlyOneProviderAndClosesItOnce() {
        var provider = mock(CooldownProvider.class);
        var service = new CooldownStorageService(provider);
        var player = UUID.randomUUID();
        when(provider.remainingMillis("shop", player)).thenReturn(123L);
        assertEquals(123L, service.remainingMillis("shop", player));
        service.apply("shop", player, 500L);
        service.clear("shop", player);
        verify(provider).apply("shop", player, 500L);
        verify(provider).clear("shop", player);
        service.shutdown();
        service.shutdown();
        verify(provider, times(1)).shutdown();
        assertThrows(IllegalStateException.class, () -> service.remainingMillis("shop", player));
    }

    @Test
    void commandNormalizationPreservesOrderAndDeduplicates() {
        assertEquals(List.of("shop", "my-menu", "namespace:menu"),
                CommandNames.normalize(List.of("/SHOP", " shop ", "My-Menu", "namespace:menu", " ")));
    }
}
