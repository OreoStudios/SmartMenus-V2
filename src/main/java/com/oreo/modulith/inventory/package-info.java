@dev.oreo.modulith.core.ApplicationModule(id = "inventory", allowedDependencies = {
    "core::configuration", "storage::cooldowns", "actions::types", "integrations::items",
    "packets::renderer", "scripting::engine", "animations::sessions", "pagination::pages", "pagination::sources", "dialogs::sessions"
}, uses = {"actions::action-contract", "actions::action-factory", "actions::condition-contract", "actions::condition-factory", "animations::animation-controller", "animations::animation-model", "animations::frame-renderer", "bedrock::form-model", "bedrock::form-opening", "bedrock::forms", "core::utilities", "dialogs::dialog-model", "dialogs::dialog-renderer", "integrations::item-contract", "packets::renderer-adapter", "pagination::pagination-access", "pagination::source-model", "scripting::script-compat", "storage::cooldown-model", "storage::gate"})
package com.oreo.modulith.inventory;
