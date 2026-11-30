package com.oreo.modulith.scripting.infra;

import org.bukkit.plugin.java.JavaPlugin;
import com.oreo.modulith.scripting.api.ScriptingApi;
import com.oreo.modulith.scripting.domain.SimpleExpression;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import javax.script.Bindings;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import javax.script.SimpleBindings;

public final class Jsr223ScriptRuntime implements ScriptingApi {

    private final JavaPlugin plugin;
    private final List<String> engineNames;
    private ScriptEngine engine;
    private boolean unavailableWarned = false;
    private boolean initialized = false;

    public Jsr223ScriptRuntime(JavaPlugin plugin, List<String> engineNames) {
        this.plugin = plugin;
        this.engineNames = List.copyOf(engineNames);
    }

    private ScriptEngine getEngine() {
        if (initialized) return engine;
        initialized = true;

        ScriptEngineManager manager = new ScriptEngineManager();

        for (String name : engineNames) {
            engine = manager.getEngineByName(name);
            if (engine != null) break;
        }
        if (engine == null && !unavailableWarned) {
            unavailableWarned = true;
            plugin.getLogger().warning(
                    "[SmartMenus] Script conditions/actions require Nashorn (Java 8-14) or GraalVM JavaScript. " +
                    "Scripts will be skipped on this server.");
        }
        return engine;
    }

    public boolean evalCondition(String script, Player player) {
        if (script == null || script.isEmpty()) return false;

        if (player != null) script = resolvePlaceholders(script, player);

        ScriptEngine eng = getEngine();
        if (eng == null) {

            return SimpleExpression.evaluate(script.trim());
        }
        try {
            Bindings bindings = new SimpleBindings();
            bindings.put("player", player);
            Object result = eng.eval(script, bindings);
            if (result instanceof Boolean) return (Boolean) result;
            if (result instanceof Number) return ((Number) result).doubleValue() != 0;
            if (result instanceof String) return Boolean.parseBoolean((String) result);
            return result != null;
        } catch (ScriptException e) {
            plugin.getLogger().warning("ScriptCondition error: " + e.getMessage());
            return false;
        }
    }

    private String resolvePlaceholders(String text, Player player) {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
            return text;
        }
        try {
            Class<?> papiClass = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
            return (String) papiClass.getMethod("setPlaceholders", Player.class, String.class)
                    .invoke(null, player, text);
        } catch (Exception e) {
            return text;
        }
    }

    public void evalAction(String script, Player player) {
        ScriptEngine eng = getEngine();
        if (eng == null) return;
        if (script == null || script.isEmpty()) return;
        try {
            Bindings bindings = new SimpleBindings();
            bindings.put("player", player);
            bindings.put("plugin", plugin);
            eng.eval(script, bindings);
        } catch (ScriptException e) {
            plugin.getLogger().warning("ScriptAction error: " + e.getMessage());
        }
    }
}
