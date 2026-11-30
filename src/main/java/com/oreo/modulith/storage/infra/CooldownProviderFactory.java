package com.oreo.modulith.storage.infra;

import com.oreo.SmartMenus;
import com.oreo.modulith.storage.domain.StorageBackend;
import com.oreo.modulith.storage.api.provider.CooldownProvider;
import com.oreo.modulith.storage.infra.providers.PDCCooldownProvider;
import com.oreo.modulith.storage.infra.providers.RedisCooldownProvider;
import com.oreo.modulith.storage.infra.providers.YamlCooldownProvider;

/** Existing provider implementations remain compatible with installed configuration. */
public final class CooldownProviderFactory {
    private CooldownProviderFactory() {}

    public static CooldownProvider create(SmartMenus plugin) {
        var config = plugin.getConfig();
        return switch (StorageBackend.parse(config.getString("cooldown-storage.type", "YAML"))) {
            case REDIS -> {
                String host = config.getString("cooldown-storage.redis.host", "localhost");
                int port = config.getInt("cooldown-storage.redis.port", 6379);
                String password = config.getString("cooldown-storage.redis.password", "");
                int database = config.getInt("cooldown-storage.redis.database", 0);
                plugin.getLogger().info("[Cooldowns] Storage: REDIS (" + host + ":" + port + ")");
                yield new RedisCooldownProvider(host, port, password, database);
            }
            case PDC -> {
                plugin.getLogger().info("[Cooldowns] Storage: PDC (single-server, player must be online)");
                yield new PDCCooldownProvider(plugin);
            }
            case YAML -> {
                plugin.getLogger().info("[Cooldowns] Storage: YAML");
                yield new YamlCooldownProvider(plugin);
            }
        };
    }
}
