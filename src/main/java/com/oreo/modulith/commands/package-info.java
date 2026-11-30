@dev.oreo.modulith.core.ApplicationModule(id = "commands", allowedDependencies = {
    "inventory::menus", "editor::editor", "bedrock::forms", "converters::conversion",
    "integrations::items", "integrations::events"
}, uses = {"inventory::menu-model", "inventory::menu-opening"})
package com.oreo.modulith.commands;
