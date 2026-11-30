package com.oreo.modulith.scripting.api;

import com.oreo.script.SmartMenusScriptEngine;
import dev.oreo.modulith.core.ModuleApi;

/** Transitional contract: existing action and condition callers retain the same engine. */
@ModuleApi("engine")
public interface ScriptingApi {
    SmartMenusScriptEngine engine();
}
