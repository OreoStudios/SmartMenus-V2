@dev.oreo.modulith.core.ApplicationModule(id = "inventory", allowedDependencies = {
    "core::configuration", "storage::cooldowns", "actions::types", "integrations::items",
    "packets::renderer", "scripting::engine", "animations::sessions", "pagination::pages", "pagination::sources", "dialogs::sessions"
})
package com.oreo.modulith.inventory;
