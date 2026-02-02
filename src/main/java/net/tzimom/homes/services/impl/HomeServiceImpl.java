package net.tzimom.homes.services.impl;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.tzimom.homes.config.services.ConfigService;
import net.tzimom.homes.models.Home;
import net.tzimom.homes.repositories.HomeRepository;
import net.tzimom.homes.results.DeleteHomeResult;
import net.tzimom.homes.results.RenameHomeResult;
import net.tzimom.homes.results.SetHomeResult;
import net.tzimom.homes.results.TeleportHomeResult;
import net.tzimom.homes.services.HomeService;

public class HomeServiceImpl implements HomeService {
    private final Plugin plugin;
    private final ConfigService configService;
    private final HomeRepository homeRepository;

    public HomeServiceImpl(Plugin plugin, ConfigService configService, HomeRepository homeRepository) {
        this.plugin = plugin;
        this.configService = configService;
        this.homeRepository = homeRepository;
    }

    @Override
    public CompletableFuture<Collection<Home>> getHomes(UUID playerId) {
        return homeRepository.find(playerId);
    }

    private CompletableFuture<SetHomeResult> setHome(UUID playerId, Home home) {
        return homeRepository.save(playerId, home).thenApply(oldHome -> oldHome
                .<SetHomeResult>map(SetHomeResult.Replaced::new)
                .orElse(new SetHomeResult.Created()));
    }

    @Override
    public CompletableFuture<SetHomeResult> setHome(UUID playerId, String homeName, Location location) {
        var home = new Home(homeName, location);
        var homeLimit = configService.config().homeLimit();

        if (homeLimit == null)
            return setHome(playerId, home);

        return homeRepository.find(playerId, homeName).thenApply(Optional::isPresent).thenCompose(exists -> {
            if (exists)
                return setHome(playerId, home);

            return homeRepository.count(playerId).thenCompose(homeCount -> {
                if (homeCount >= homeLimit)
                    return CompletableFuture.completedFuture(new SetHomeResult.LimitReached(homeLimit));

                return setHome(playerId, home);
            });
        });
    }

    @Override
    public CompletableFuture<RenameHomeResult> renameHome(UUID playerId, String oldName, String newName) {
        return homeRepository.rename(playerId, oldName, newName).thenApply(home -> home
                .map(Home::name).<RenameHomeResult>map(RenameHomeResult.Renamed::new)
                .orElse(new RenameHomeResult.NotFound()));
    }

    @Override
    public CompletableFuture<DeleteHomeResult> deleteHome(UUID playerId, String homeName) {
        return homeRepository.delete(playerId, homeName).thenApply(home -> home
                .<DeleteHomeResult>map(DeleteHomeResult.Deleted::new)
                .orElse(new DeleteHomeResult.NotFound()));
    }

    @Override
    public CompletableFuture<TeleportHomeResult> teleportToHome(Player player, String homeName) {
        var playerId = player.getUniqueId();

        return homeRepository.find(playerId, homeName).<TeleportHomeResult>thenApply(home -> {
            if (home.isEmpty())
                return new TeleportHomeResult.NotFound();

            var location = home.get().location();
            Bukkit.getScheduler().scheduleSyncDelayedTask(plugin, () -> player.teleport(location));

            return new TeleportHomeResult.Success();
        });
    }

    @Override
    public CompletableFuture<Suggestions> suggestHomeNames(
            CommandContext<CommandSourceStack> context,
            SuggestionsBuilder builder) {
        var source = context.getSource();
        var executor = source.getExecutor();

        if (!(executor instanceof Player player))
            return builder.buildFuture();

        var playerId = player.getUniqueId();

        return getHomes(playerId).thenCompose(homes -> {
            homes.stream().map(Home::name)
                    .filter(name -> name.toLowerCase().startsWith(builder.getRemaining().toLowerCase()))
                    .forEach(builder::suggest);

            return builder.buildFuture();
        });
    }
}
