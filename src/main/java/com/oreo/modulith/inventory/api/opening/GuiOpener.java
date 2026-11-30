package com.oreo.modulith.inventory.api.opening;

import com.oreo.modulith.inventory.api.sessions.NavigationManager;
import com.oreo.modulith.inventory.api.model.GuiDefinition;
import com.oreo.modulith.inventory.api.model.MenuContext;

import com.oreo.SmartMenus;
import com.oreo.modulith.bedrock.api.BedrockApi;
import com.oreo.modulith.actions.api.conditions.Condition;
import com.oreo.modulith.actions.api.conditions.ConditionFlow;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class GuiOpener {

    private GuiOpener() {
    }

    /** How a GUI open should behave regarding requirement/cooldown checks and Bedrock handling. */
    public record OpenOptions(boolean checkRequirements, boolean checkCooldown, boolean allowBedrockAutoConvert) {

        /** Player-initiated open: enforce requirements and cooldowns, allow Bedrock auto-conversion. */
        public static OpenOptions checked() {
            return new OpenOptions(true, true, true);
        }

        /** Programmatic open (action/command/back): skip requirement and cooldown checks. */
        public static OpenOptions unchecked() {
            return new OpenOptions(false, false, true);
        }

        /** Like {@link #unchecked()} but without the Bedrock auto-conversion fallback. */
        public static OpenOptions uncheckedNoBedrockConvert() {
            return new OpenOptions(false, false, false);
        }
    }

    public static boolean open(SmartMenus plugin, Player player, GuiDefinition def, OpenOptions options) {
        return open(plugin, player, def, options, null);
    }

    /**
     * Opens a menu for {@code player} (the viewer) optionally displaying {@code target}'s data.
     *
     * <p>When {@code target} is non-null and differs from the viewer, a {@link MenuContext} is passed
     * to the menu so data sources such as {@code PLAYER_ENDERCHEST} resolve against the target.</p>
     */
    public static boolean open(SmartMenus plugin, Player player, GuiDefinition def, OpenOptions options, Player target) {
        if (def == null) return false;

        if (options.checkRequirements() || def.getNativeDialog() != null) {
            if (def.getOpenRequirements().stream().anyMatch(Condition::requiresAsync)) {
                ConditionFlow.check(plugin, player, def.getOpenRequirements(), () -> {
                    if (plugin.getInventoryApi() != null && plugin.getInventoryApi().find(def.getId()) == def)
                        openChecked(plugin, player, def, options, target);
                });
                return true; // accepted; the actual open follows asynchronous authorization
            }
            for (Condition req : def.getOpenRequirements()) {
                if (!req.check(player)) {
                    player.sendMessage(req.getErrorMessage(player));
                    return false;
                }
            }
        }
        return openChecked(plugin, player, def, options, target);
    }

    private static boolean openChecked(SmartMenus plugin, Player player, GuiDefinition def, OpenOptions options, Player target) {
        if ((options.checkCooldown() || def.getNativeDialog() != null) && plugin.getCooldownGate() != null
                && !plugin.getCooldownGate().tryUse(player, def.getOpenCooldown())) {
            return false;
        }

        com.oreo.modulith.dialogs.infra.paper.PaperDialogSender.invalidateNative(player.getUniqueId());
        if (def.getNativeDialog() != null) {
            try {
                com.oreo.modulith.dialogs.infra.paper.PaperDialogSender.sendNative(plugin, player, def);
                String id = def.getId();
                if (id != null && !id.equals(NavigationManager.peekCurrent(player.getUniqueId()))) {
                    NavigationManager.push(player.getUniqueId(), id);
                }
                return true;
            } catch (RuntimeException | LinkageError e) {
                plugin.getLogger().warning("Failed to open dialog " + def.getId() + ": " + e.getMessage());
                player.sendMessage("This dialog is unavailable.");
                return false;
            }
        }

        BedrockApi bm = plugin.getBedrockApi();
        if (bm != null) {
            if (bm.openForBedrock(player, def)) return true;
            if (options.allowBedrockAutoConvert() && bm.autoConvertForBedrock(player, def)) return true;
        }

        Map<String, Object> properties = new HashMap<>();
        // Always record a context so the provider can distinguish viewer/target uniformly.
        properties.put(MenuContext.PROPERTY_KEY,
                new MenuContext(player, (target != null && !target.equals(player)) ? target : null));
        def.createInventory(plugin.getInventoryManager(), plugin, player).open(player, properties);

        // Record the open in the navigation history so the BACK action can return here.
        // Skip consecutive duplicates (e.g. a refresh re-opening the same menu).
        String id = def.getId();
        if (id != null && !id.equals(NavigationManager.peekCurrent(player.getUniqueId()))) {
            NavigationManager.push(player.getUniqueId(), id);
        }
        return true;
    }
}
