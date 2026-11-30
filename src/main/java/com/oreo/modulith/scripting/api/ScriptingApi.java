package com.oreo.modulith.scripting.api;

import dev.oreo.modulith.core.ModuleApi;
import org.bukkit.entity.Player;

/** Named scripting contract; no consumer needs a concrete runtime implementation. */
@ModuleApi("engine")
public interface ScriptingApi {
    boolean evalCondition(String script, Player player);
    void evalAction(String script, Player player);
}
