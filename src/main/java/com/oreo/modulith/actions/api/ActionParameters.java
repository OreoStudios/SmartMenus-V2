package com.oreo.modulith.actions.api;

import com.oreo.SmartMenus;
import java.util.Objects;

public record ActionParameters(SmartMenus plugin) {
    public ActionParameters { Objects.requireNonNull(plugin); }
}
