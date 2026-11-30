@dev.oreo.modulith.core.ApplicationModule(id = "commands", allowedDependencies = {
    "inventory::menus", "editor::editor", "bedrock::forms", "converters::conversion",
    "integrations::items", "integrations::events"
}, uses = {"core::utilities", "inventory::item-levels", "inventory::menu-model", "inventory::menu-opening"})
package com.oreo.modulith.commands;
