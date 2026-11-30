@dev.oreo.modulith.core.ApplicationModule(id = "inventory", allowedDependencies = {
    "core::configuration", "storage::cooldowns", "actions::types", "integrations::items",
    "packets::renderer", "scripting::engine", "animations::sessions", "pagination::pages", "pagination::sources", "dialogs::sessions"
}, uses = {"pagination::source-model", "pagination::pagination-access", "packets::renderer-adapter"})
package com.oreo.modulith.inventory;
