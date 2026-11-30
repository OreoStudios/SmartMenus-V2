package com.oreo.modulith.packets.api;

import com.oreo.SmartMenus;
import java.util.Objects;

public record PacketParameters(SmartMenus plugin) {
    public PacketParameters { Objects.requireNonNull(plugin); }
}
