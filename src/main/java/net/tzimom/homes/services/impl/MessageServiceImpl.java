package net.tzimom.homes.services.impl;

import java.util.Collection;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.tzimom.homes.models.Home;
import net.tzimom.homes.results.SetHomeResult;
import net.tzimom.homes.services.HomeService;
import net.tzimom.homes.services.MessageService;

public class MessageServiceImpl implements MessageService {
    private final HomeService homeService;

    public MessageServiceImpl(HomeService homeService) {
        this.homeService = homeService;
    }

    @Override
    public Component notAPlayer() {
        return Component.text("Only players can have homes.").color(NamedTextColor.RED);
    }

    @Override
    public Component noHomes() {
        return Component.text("You currently don't have any homes.").color(NamedTextColor.RED);
    }

    private Component homesListBody(Collection<Home> homes) {
        var component = Component.empty();

        for (var home : homes)
            component = component.append(Component.newline())
                    .append(Component.text("- ").color(NamedTextColor.DARK_GRAY))
                    .append(Component.text(home.name()).color(NamedTextColor.GREEN)
                            .hoverEvent(HoverEvent.showText(locationInfo(home.location()))));

        return component;
    }

    @Override
    public Component homesList(Collection<Home> homes) {
        return Component.text("Your homes ").color(NamedTextColor.GRAY)
                .append(Component.text("(").color(NamedTextColor.DARK_GRAY))
                .append(Component.text(homes.size()).color(NamedTextColor.GREEN))
                .append(Component.text(")").color(NamedTextColor.DARK_GRAY))
                .append(Component.text(":").color(NamedTextColor.GRAY))
                .append(homesListBody(homes));
    }

    @Override
    public Component homesList(Collection<Home> homes, int homeLimit) {
        return Component.text("Your homes ").color(NamedTextColor.GRAY)
                .append(Component.text("(").color(NamedTextColor.DARK_GRAY))
                .append(Component.text(homes.size()).color(NamedTextColor.GREEN))
                .append(Component.text(" / ").color(NamedTextColor.DARK_GRAY))
                .append(Component.text(homeLimit).color(NamedTextColor.GREEN))
                .append(Component.text(")").color(NamedTextColor.DARK_GRAY))
                .append(Component.text(":").color(NamedTextColor.GRAY))
                .append(homesListBody(homes));
    }

    @Override
    public Component homeNotFound(String name) {
        return Component
                .text("A home with the name \"").color(NamedTextColor.RED)
                .append(Component.text(name).color(NamedTextColor.WHITE))
                .append(Component.text("\" could not be found.").color(NamedTextColor.RED));
    }

    @Override
    public Component homeLimitReached(int limit) {
        return Component
                .text("The home limit of ").color(NamedTextColor.RED)
                .append(Component.text(limit).color(NamedTextColor.WHITE))
                .append(Component.text(" has been reached.").color(NamedTextColor.RED));
    }

    @Override
    public Component homeCreated(String name) {
        return Component.text("A new home with the name \"").color(NamedTextColor.GRAY)
                .append(Component.text(name).color(NamedTextColor.GREEN))
                .append(Component.text("\" has been set.").color(NamedTextColor.GRAY));
    }

    @Override
    public Component homeReplaced(UUID playerId, Home oldHome, Player player) {
        return Component
                .text("The home \"").color(NamedTextColor.GRAY)
                .append(Component.text(oldHome.name()).color(NamedTextColor.GREEN))
                .append(Component.text("\" has been updated.").color(NamedTextColor.GRAY))
                .appendNewline()
                .append(Component.text("Old Location: ").color(NamedTextColor.GRAY))
                .append(locationInfo(oldHome.location()))
                .appendSpace()
                .append(revertButton(playerId, oldHome, player));
    }

    @Override
    public Component homeRenamed(String oldName, String newName) {
        return Component.text("The home \"").color(NamedTextColor.GRAY)
                .append(Component.text(oldName).color(NamedTextColor.GREEN))
                .append(Component.text("\" has been renamed to \"").color(NamedTextColor.GRAY))
                .append(Component.text(newName).color(NamedTextColor.GREEN))
                .append(Component.text("\".").color(NamedTextColor.GRAY));
    }

    @Override
    public Component homeDeleted(UUID playerId, Home home, Player player) {
        return Component
                .text("The home \"").color(NamedTextColor.GRAY)
                .append(Component.text(home.name()).color(NamedTextColor.GREEN))
                .append(Component.text("\" has been deleted.").color(NamedTextColor.GRAY))
                .appendNewline()
                .append(Component.text("Location: ").color(NamedTextColor.GRAY))
                .append(locationInfo(home.location()))
                .appendSpace()
                .append(revertButton(playerId, home, player));
    }

    @Override
    public Component locationInfo(Location location) {
        return Component.text(location.getBlockX()).color(NamedTextColor.GRAY)
                .append(Component.text(" / ").color(NamedTextColor.DARK_GRAY))
                .append(Component.text(location.getBlockY()).color(NamedTextColor.GRAY))
                .append(Component.text(" / ").color(NamedTextColor.DARK_GRAY))
                .append(Component.text(location.getBlockZ()).color(NamedTextColor.GRAY));
    }

    @Override
    public Component revertButton(UUID playerId, Home home, Player player) {
        return Component.text("[").color(NamedTextColor.DARK_GRAY)
                .append(Component.text("REVERT").color(NamedTextColor.RED)
                        .decorate(TextDecoration.BOLD)
                        .clickEvent(ClickEvent.callback(_audience -> {
                            homeService.setHome(playerId, home.name(), home.location()).thenAccept(result -> {
                                player.sendMessage(switch (result) {
                                    case SetHomeResult.Created() -> homeCreated(home.name());
                                    case SetHomeResult.Replaced(var oldHome) -> homeReplaced(playerId, oldHome, player);
                                    case SetHomeResult.LimitReached(var limit) -> homeLimitReached(limit);
                                });
                            });
                        })))
                .append(Component.text("]").color(NamedTextColor.DARK_GRAY));
    }
}
