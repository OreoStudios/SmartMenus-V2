package fr.elias.oessentials.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

/** Test-only public contract fixture. */
public interface IWarpsAPI {
    Location getWarp(String name);
    boolean canUse(Player player, String name);
}
