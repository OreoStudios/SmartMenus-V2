package com.oreo.modulith.storage.api;

import dev.oreo.modulith.core.ModuleApi;
import java.util.UUID;

/** Persistence contract for cooldown consumers; no Redis or YAML details are exposed. */
@ModuleApi("cooldowns")
public interface CooldownStorageApi {
    long remainingMillis(String id, UUID player);
    void apply(String id, UUID player, long durationMillis);
    void clear(String id, UUID player);
}
