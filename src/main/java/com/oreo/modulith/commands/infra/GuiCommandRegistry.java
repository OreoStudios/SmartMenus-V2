package com.oreo.modulith.commands.infra;

import com.oreo.SmartMenus;
import com.oreo.modulith.inventory.api.model.GuiDefinition;
import com.oreo.modulith.inventory.api.opening.GuiOpener.OpenOptions;
import com.oreo.modulith.commands.api.CommandRegistryApi;
import com.oreo.modulith.commands.domain.CommandNames;
import com.oreo.modulith.inventory.api.InventoryApi;
import com.oreo.modulith.core.api.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.lang.reflect.Field;
import java.util.*;
import java.util.logging.Level;

/** Owns dynamic commands and removes only entries that still refer to its own command objects. */
public final class GuiCommandRegistry implements CommandRegistryApi {
    private final SmartMenus plugin;
    private final InventoryApi inventory;
    private final Map<String, Command> owned = new LinkedHashMap<>();
    public GuiCommandRegistry(SmartMenus plugin, InventoryApi inventory) {
        this.plugin = plugin;
        this.inventory = inventory;
    }

    public synchronized void registerAll() {
        try {
            CommandMap commandMap = getCommandMap();
            Map<String, Command> knownCommands = getKnownCommands(commandMap);

            for (String guiId : inventory.ids()) {
                GuiDefinition definition = inventory.find(guiId);
                if (definition == null || definition.getCommands().isEmpty()) continue;

                List<String> normalized = CommandNames.normalize(definition.getCommands());
                if (normalized.isEmpty()) continue;

                List<String> safeNames = new ArrayList<>();
                for (String name : normalized) {
                    String key = name.toLowerCase(Locale.ENGLISH);
                    Command existing = knownCommands.get(key);
                    if (existing != null || knownCommands.containsKey("smartmenus:" + key)) {
                        plugin.getLogger().warning("Skipping command '/" + name
                                + "' for GUI '" + guiId
                                + "' — already registered by another plugin and will NOT be overridden.");
                        continue;
                    }
                    safeNames.add(name);
                }

                if (safeNames.isEmpty()) {
                    plugin.getLogger().warning("GUI '" + guiId
                            + "' has no available command names — all aliases conflict with other plugins.");
                    continue;
                }

                String primary = safeNames.get(0);
                List<String> aliases = safeNames.size() > 1
                        ? new ArrayList<>(safeNames.subList(1, safeNames.size()))
                        : Collections.emptyList();

                Command cmd = new Command(primary) {
                    @Override
                    public boolean execute(CommandSender sender, String label, String[] args) {
                        if (!(sender instanceof Player)) {
                            plugin.getMessageManager().send(sender, "general.player_only");
                            return true;
                        }

                        Player player = (Player) sender;

                        if (!player.hasPermission("smartmenus.command." + guiId)
                                && !player.hasPermission("ogui.command." + guiId)) {
                            plugin.getMessageManager().send(player, "general.no_permission");
                            return true;
                        }

                        // Optional target player: "/<cmd> <player>" opens the menu for the sender
                        // (the viewer) while displaying the named player's data (the target).
                        // Data sources such as PLAYER_ENDERCHEST then resolve against the target.
                        Player target = null;
                        if (args.length > 1) {
                            player.sendMessage(ColorUtil.color("&cUsage: &f/" + label + " [player]"));
                            return true;
                        }
                        if (args.length == 1) {
                            target = Bukkit.getPlayerExact(args[0]);
                            if (target == null) {
                                player.sendMessage(ColorUtil.color("&cThat player is not online: &f" + args[0]));
                                return true;
                            }
                            if (!target.equals(player)
                                    && !player.hasPermission("smartmenus.command." + guiId + ".others")
                                    && !player.hasPermission("smartmenus.command.others")) {
                                player.sendMessage(ColorUtil.color("&cYou don't have permission to open this menu for another player."));
                                return true;
                            }
                        }

                        inventory.open(player, definition, OpenOptions.checked(), target);
                        return true;
                    }

                    @Override
                    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
                        if (args.length == 1 && sender instanceof Player p
                                && (p.hasPermission("smartmenus.command." + guiId + ".others")
                                    || p.hasPermission("smartmenus.command.others"))) {
                            String prefix = args[0].toLowerCase(Locale.ENGLISH);
                            List<String> names = new ArrayList<>();
                            for (Player online : Bukkit.getOnlinePlayers()) {
                                if (online.getName().toLowerCase(Locale.ENGLISH).startsWith(prefix)) {
                                    names.add(online.getName());
                                }
                            }
                            return names;
                        }
                        return Collections.emptyList();
                    }
                };

                cmd.setAliases(new ArrayList<>(aliases));
                cmd.setDescription("Opens the " + definition.getTitle() + " menu");
                cmd.setPermission("smartmenus.command." + guiId);

                cmd.register(commandMap);

                knownCommands.put(primary.toLowerCase(Locale.ENGLISH), cmd);
                knownCommands.put(("smartmenus:" + primary).toLowerCase(Locale.ENGLISH), cmd);
                owned.put(primary.toLowerCase(Locale.ENGLISH), cmd);
                owned.put("smartmenus:" + primary.toLowerCase(Locale.ENGLISH), cmd);

                for (String a : aliases) {
                    knownCommands.put(a.toLowerCase(Locale.ENGLISH), cmd);
                    knownCommands.put(("smartmenus:" + a).toLowerCase(Locale.ENGLISH), cmd);
                    owned.put(a.toLowerCase(Locale.ENGLISH), cmd);
                    owned.put("smartmenus:" + a.toLowerCase(Locale.ENGLISH), cmd);
                }

                Map<String, String> replacements = new HashMap<>();
                replacements.put("command", primary + (aliases.isEmpty() ? "" : " (aliases: " + String.join(", ", aliases) + ")"));
                replacements.put("gui", guiId);
                plugin.getLogger().info(plugin.getMessageManager().getMessage("loading.command_registered", replacements));
            }

        } catch (Exception e) {
            Map<String, String> replacements = new HashMap<>();
            replacements.put("error", e.getMessage());
            plugin.getLogger().log(Level.SEVERE, plugin.getMessageManager().getMessage("errors.command_register_failed", replacements), e);
        }
    }


    @Override public synchronized void unregisterAll() {
        try {
            CommandMap map = getCommandMap();
            Map<String, Command> commands = getKnownCommands(map);
            owned.forEach((name, command) -> commands.remove(name, command));
            new LinkedHashSet<>(owned.values()).forEach(command -> command.unregister(map));
            owned.clear();
        } catch (Exception failure) {
            plugin.getLogger().log(Level.WARNING, "Failed to unregister GUI commands", failure);
        }
    }

    private CommandMap getCommandMap() throws Exception {
        Class<?> clazz = plugin.getServer().getClass();
        while (clazz != null) {
            try {
                Field commandMapField = clazz.getDeclaredField("commandMap");
                commandMapField.setAccessible(true);
                return (CommandMap) commandMapField.get(plugin.getServer());
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new Exception("Could not find commandMap field in server class hierarchy");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Command> getKnownCommands(CommandMap commandMap) throws Exception {
        Class<?> clazz = commandMap.getClass();
        while (clazz != null) {
            try {
                Field knownCommandsField = clazz.getDeclaredField("knownCommands");
                knownCommandsField.setAccessible(true);
                return (Map<String, Command>) knownCommandsField.get(commandMap);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new Exception("Could not find knownCommands field in CommandMap hierarchy");
    }

}
