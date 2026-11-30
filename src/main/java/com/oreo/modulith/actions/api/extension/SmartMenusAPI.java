package com.oreo.modulith.actions.api.extension;

import com.oreo.SmartMenus;
import com.oreo.modulith.actions.api.ActionRegistryApi;
import com.oreo.modulith.actions.api.ActionRegistryFactory;
import com.oreo.modulith.actions.api.execution.Action;
import com.oreo.modulith.actions.application.execution.ActionFactory;
import com.oreo.modulith.actions.api.conditions.Condition;
import com.oreo.modulith.actions.application.conditions.ConditionFactory;
import com.oreo.modulith.inventory.api.model.GuiDefinition;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public final class SmartMenusAPI {

    private static volatile SmartMenusAPI instance;

    private final SmartMenus plugin;

    private final ActionRegistryApi registry;

    private SmartMenusAPI(SmartMenus plugin, ActionRegistryApi registry) {
        this.plugin = plugin;
        this.registry = registry;
    }

    public static void init(SmartMenus plugin) {
        init(plugin, ActionRegistryFactory.create());
    }

    public static void init(SmartMenus plugin, ActionRegistryApi registry) {
        instance = new SmartMenusAPI(plugin, registry);
        ActionFactory.setCustomRegistry(registry.actionFactories());
        ConditionFactory.setCustomRegistry(registry.conditionFactories());
    }

    /** Release the custom action/condition registry when its owning module stops. */
    public static void shutdown(SmartMenus plugin) {
        if (instance == null || instance.plugin != plugin) return;
        ActionFactory.setCustomRegistry(null);
        ConditionFactory.setCustomRegistry(null);
        instance.registry.clear();
        instance = null;
    }

    public static SmartMenusAPI get() {
        return instance;
    }

    public static SmartMenusAPI require() {
        if (instance == null) {
            throw new IllegalStateException("SmartMenus is not loaded. Make sure 'depend: [SmartMenus]' is in your plugin.yml.");
        }
        return instance;
    }

    private GuiDefinition findGui(String guiId) {
        var menus = plugin.getInventoryApi();
        return menus != null ? menus.find(guiId) : plugin.getGuiRegistry().getGui(guiId);
    }

    public boolean openGui(Player player, String guiId) {
        GuiDefinition def = findGui(guiId);
        if (def == null) return false;
        return com.oreo.modulith.inventory.api.opening.GuiOpener.open(plugin, player, def,
                com.oreo.modulith.inventory.api.opening.GuiOpener.OpenOptions.unchecked());
    }

    public boolean openGui(Player player, String guiId, Map<String, String> args) {
        GuiDefinition def = findGui(guiId);
        if (def == null) return false;
        com.oreo.modulith.inventory.api.sessions.ArgManager.store(player.getUniqueId(), args);
        return com.oreo.modulith.inventory.api.opening.GuiOpener.open(plugin, player, def,
                com.oreo.modulith.inventory.api.opening.GuiOpener.OpenOptions.unchecked());
    }

    /**
     * Opens a GUI for {@code viewer} while displaying {@code target}'s data.
     *
     * <p>The viewer is the player who has the menu open; the target is the player whose data
     * dynamic sources (e.g. {@code PLAYER_ENDERCHEST}, {@code PLAYER_INVENTORY}) resolve against.
     * Passing {@code null} (or the viewer) as the target behaves like {@link #openGui(Player, String)}.</p>
     *
     * @return {@code false} if the GUI id is unknown
     */
    public boolean openGuiFor(Player viewer, String guiId, Player target) {
        GuiDefinition def = findGui(guiId);
        if (def == null) return false;
        return com.oreo.modulith.inventory.api.opening.GuiOpener.open(plugin, viewer, def,
                com.oreo.modulith.inventory.api.opening.GuiOpener.OpenOptions.unchecked(), target);
    }

    public boolean isGuiLoaded(String guiId) {
        return findGui(guiId) != null;
    }

    public GuiDefinition getGui(String guiId) {
        return findGui(guiId);
    }

    public Set<String> getGuiIds() {
        var menus = plugin.getInventoryApi();
        return menus != null ? menus.ids() : Collections.unmodifiableSet(plugin.getGuiRegistry().getGuiIds());
    }

    public void reloadGuis() {
        plugin.reloadGuis();
    }

    public boolean evalConditionScript(String script, Player player) {
        return plugin.getScriptEngine().evalCondition(script, player);
    }

    public void evalActionScript(String script, Player player) {
        plugin.getScriptEngine().evalAction(script, player);
    }

    public void registerAction(String type, Function<Map<String, Object>, Action> factory) {
        String key = registry.registerAction(type, factory);
        plugin.getLogger().info("[SmartMenus API] Registered custom action type: " + key);
    }

    public void unregisterAction(String type) {
        registry.unregisterAction(type);
    }

    public void registerCondition(String type, ConditionParser factory) {
        String key = registry.registerCondition(type, factory);
        plugin.getLogger().info("[SmartMenus API] Registered custom condition type: " + key);
    }

    public void unregisterCondition(String type) {
        registry.unregisterCondition(type);
    }

    @FunctionalInterface
    public interface ConditionParser {

        Condition parse(SmartMenus plugin, org.bukkit.configuration.ConfigurationSection section);
    }

    public SmartMenus getPlugin() {
        return plugin;
    }
}
