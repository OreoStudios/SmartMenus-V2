package com.oreo.modulith.bedrock.domain;

import java.util.UUID;

public final class FloodgateIdentity {
    private FloodgateIdentity() {}
    public static boolean matches(UUID uuid) {
        return uuid.toString().startsWith("00000000-0000-0000-");
    }
}
