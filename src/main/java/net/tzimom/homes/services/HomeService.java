package net.tzimom.homes.services;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.tzimom.homes.models.Home;
import net.tzimom.homes.results.DeleteHomeResult;
import net.tzimom.homes.results.RenameHomeResult;
import net.tzimom.homes.results.SetHomeResult;
import net.tzimom.homes.results.TeleportHomeResult;

public interface HomeService {
    CompletableFuture<Collection<Home>> getHomes(UUID playerId);
    CompletableFuture<SetHomeResult> setHome(UUID playerId, String homeName, Location location);
    CompletableFuture<RenameHomeResult> renameHome(UUID playerId, String oldName, String newName);
    CompletableFuture<DeleteHomeResult> deleteHome(UUID playerId, String homeName);

    CompletableFuture<TeleportHomeResult> teleportToHome(Player player, String homeName);

    CompletableFuture<Suggestions> suggestHomeNames(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder);
}
