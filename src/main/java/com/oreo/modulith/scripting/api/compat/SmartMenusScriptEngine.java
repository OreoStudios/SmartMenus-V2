package com.oreo.modulith.scripting.api.compat;

import com.oreo.SmartMenus;
import com.oreo.modulith.scripting.api.ScriptingApi;
import com.oreo.modulith.scripting.api.ScriptingFactory;
import com.oreo.modulith.scripting.api.ScriptingParameters;
import org.bukkit.entity.Player;
import java.util.Objects;

/** Compatibility facade for existing SmartMenus consumers. */
public class SmartMenusScriptEngine implements ScriptingApi {
    private final ScriptingApi delegate;

    public SmartMenusScriptEngine(SmartMenus plugin) {
        this(ScriptingFactory.create(ScriptingParameters.defaults(plugin)), true);
    }

    private SmartMenusScriptEngine(ScriptingApi delegate, boolean ignored) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    public static SmartMenusScriptEngine fromModule(ScriptingApi delegate) {
        return new SmartMenusScriptEngine(delegate, true);
    }

    public boolean evalCondition(String script, Player player) {
        return delegate.evalCondition(script, player);
    }

    public void evalAction(String script, Player player) {
        delegate.evalAction(script, player);
    }
}
