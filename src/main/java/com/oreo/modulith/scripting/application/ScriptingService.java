package com.oreo.modulith.scripting.application;

import com.oreo.modulith.scripting.api.ScriptingApi;
import org.bukkit.entity.Player;
import java.util.Objects;

/** Application service delegates execution to the configured runtime adapter. */
public final class ScriptingService implements ScriptingApi {
    private final ScriptingApi runtime;

    public ScriptingService(ScriptingApi runtime) {
        this.runtime = Objects.requireNonNull(runtime);
    }

    @Override public boolean evalCondition(String script, Player player) {
        return runtime.evalCondition(script, player);
    }

    @Override public void evalAction(String script, Player player) {
        runtime.evalAction(script, player);
    }
}
