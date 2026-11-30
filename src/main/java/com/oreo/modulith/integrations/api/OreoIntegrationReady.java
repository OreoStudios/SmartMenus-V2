package com.oreo.modulith.integrations.api;

import dev.oreo.modulith.core.ModuleApi;

/** Published after optional OreoEssentials services have been discovered. */
@ModuleApi("events")
public record OreoIntegrationReady(boolean economyAvailable) {}
