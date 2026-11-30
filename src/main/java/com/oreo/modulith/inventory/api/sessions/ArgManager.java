package com.oreo.modulith.inventory.api.sessions;

import com.oreo.modulith.inventory.api.MenuSessionApi.Arguments;
import com.oreo.modulith.inventory.api.MenuSessionFactory;
import java.util.Map;
import java.util.UUID;

/** Public compatibility facade for runtime-owned argument snapshots. */
public final class ArgManager {
    private static volatile Arguments service = MenuSessionFactory.create().arguments();
    private ArgManager() {}
    public static void bind(Arguments replacement) { service = replacement == null ? MenuSessionFactory.create().arguments() : replacement; }
    public static void store(UUID id, Map<String, String> playerArgs) { service.store(id, playerArgs); }
    public static String get(UUID id, String key) { return service.get(id, key); }
    public static Map<String, String> getAll(UUID id) { return service.all(id); }
    public static void clear(UUID id) { service.clear(id); }
}
