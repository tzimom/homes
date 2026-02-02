package net.tzimom.homes.services;

import java.util.Collection;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.tzimom.homes.models.Home;

public interface MessageService {
    Component notAPlayer();

    Component noHomes();
    Component homesList(Collection<Home> homes);
    Component homesList(Collection<Home> homes, int homeLimit);
    Component homeNotFound(String name);
    Component homeLimitReached(int limit);
    Component homeCreated(String name);
    Component homeReplaced(UUID playerId, Home oldHome, Player player);
    Component homeRenamed(String oldName, String newName);
    Component homeDeleted(UUID playerId, Home home, Player player);

    Component locationInfo(Location location);
    Component revertButton(UUID playerId, Home home, Player player);
}
