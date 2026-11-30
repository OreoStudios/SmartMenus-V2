package com.oreo.modulith.inventory.api;

import com.oreo.modulith.inventory.application.MenuSessionService;
import dev.oreo.modulith.core.ModuleApi;

@ModuleApi("sessions")
public final class MenuSessionFactory {
    private MenuSessionFactory() {}
    public static MenuSessionApi create() { return new MenuSessionService(); }
}
