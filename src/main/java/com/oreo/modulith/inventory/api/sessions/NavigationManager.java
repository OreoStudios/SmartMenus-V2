package com.oreo.modulith.inventory.api.sessions;

import com.oreo.modulith.inventory.api.MenuSessionApi.Navigation;
import com.oreo.modulith.inventory.api.MenuSessionFactory;
import java.util.UUID;

/** Public compatibility facade for runtime-owned navigation state. */
public final class NavigationManager {
    private static volatile Navigation service = MenuSessionFactory.create().navigation();
    private NavigationManager() {}
    public static void bind(Navigation replacement) { service = replacement == null ? MenuSessionFactory.create().navigation() : replacement; }
    public static void push(UUID playerId, String guiId) { service.push(playerId, guiId); }
    public static String pop(UUID playerId) { return service.pop(playerId); }
    public static String peekFirst(UUID playerId) { return service.peekFirst(playerId); }
    public static String peekCurrent(UUID playerId) { return service.peekCurrent(playerId); }
    public static void clearAll(UUID playerId) { service.clear(playerId); }
    public static boolean hasHistory(UUID playerId) { return service.size(playerId) > 0; }
    public static int size(UUID playerId) { return service.size(playerId); }
}
