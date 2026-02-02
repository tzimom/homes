package net.tzimom.homes.commands;

import java.util.Optional;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.tzimom.homes.config.services.ConfigService;
import net.tzimom.homes.results.DeleteHomeResult;
import net.tzimom.homes.results.RenameHomeResult;
import net.tzimom.homes.results.SetHomeResult;
import net.tzimom.homes.services.HomeService;
import net.tzimom.homes.services.MessageService;
import net.tzimom.homes.utils.PluginCommand;

public class HomesCommand implements PluginCommand {
    private final ConfigService configService;
    private final HomeService homeService;
    private final MessageService messageService;

    public HomesCommand(ConfigService configService, HomeService homeService, MessageService messageService) {
        this.configService = configService;
        this.homeService = homeService;
        this.messageService = messageService;
    }

    @Override
    public LiteralCommandNode<CommandSourceStack> createCommand() {
        return Commands.literal("homes").executes(this::listHomes)
                .then(Commands.literal("list").executes(this::listHomes))
                .then(Commands.literal("set")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests(homeService::suggestHomeNames)
                                .executes(this::setHome)))
                .then(Commands.literal("rename")
                        .then(Commands.argument("old-name", StringArgumentType.word())
                                .suggests(homeService::suggestHomeNames)
                                .then(Commands.argument("new-name", StringArgumentType.word())
                                        .executes(this::renameHome))))
                .then(Commands.literal("delete")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests(homeService::suggestHomeNames)
                                .executes(this::deleteHome)))
                .build();
    }

    private int listHomes(CommandContext<CommandSourceStack> context) {
        var source = context.getSource();
        var sender = source.getSender();
        var executor = source.getExecutor();

        if (!(executor instanceof Player player)) {
            if (executor == sender || (sender instanceof ConsoleCommandSender && executor == null))
                sender.sendMessage(messageService.notAPlayer());

            return 0;
        }

        var playerId = player.getUniqueId();

        homeService.getHomes(playerId).thenAccept(homes -> {
            if (homes.isEmpty()) {
                player.sendMessage(messageService.noHomes());
                return;
            }

            var homeLimit = configService.config().homeLimit();

            Optional.ofNullable(homeLimit).ifPresentOrElse(
                    limit -> sender.sendMessage(messageService.homesList(homes, limit)),
                    () -> sender.sendMessage(messageService.homesList(homes)));
        });

        return Command.SINGLE_SUCCESS;
    }

    private int setHome(CommandContext<CommandSourceStack> context) {
        var source = context.getSource();
        var sender = source.getSender();
        var executor = source.getExecutor();

        if (!(executor instanceof Player player)) {
            if (executor == sender || (sender instanceof ConsoleCommandSender && executor == null))
                sender.sendMessage(messageService.notAPlayer());

            return 0;
        }

        var playerId = player.getUniqueId();
        var location = player.getLocation();
        var homeName = StringArgumentType.getString(context, "name");

        homeService.setHome(playerId, homeName, location).thenAccept(result -> {
            sender.sendMessage(switch (result) {
                case SetHomeResult.Created() -> messageService.homeCreated(homeName);
                case SetHomeResult.Replaced(var oldHome) -> messageService.homeReplaced(playerId, oldHome, player);
                case SetHomeResult.LimitReached(var limit) -> messageService.homeLimitReached(limit);
            });
        });

        return Command.SINGLE_SUCCESS;
    }

    private int renameHome(CommandContext<CommandSourceStack> context) {
        var source = context.getSource();
        var sender = source.getSender();
        var executor = source.getExecutor();

        if (!(executor instanceof Player player)) {
            if (executor == sender || (sender instanceof ConsoleCommandSender && executor == null))
                sender.sendMessage(messageService.notAPlayer());

            return 0;
        }

        var playerId = player.getUniqueId();
        var homeName = StringArgumentType.getString(context, "old-name");
        var newName = StringArgumentType.getString(context, "new-name");

        homeService.renameHome(playerId, homeName, newName).thenAccept(result -> {
            sender.sendMessage(switch (result) {
                case RenameHomeResult.Renamed(var oldName) -> messageService.homeRenamed(oldName, newName);
                case RenameHomeResult.NotFound() -> messageService.homeNotFound(homeName);
            });
        });

        return Command.SINGLE_SUCCESS;
    }

    private int deleteHome(CommandContext<CommandSourceStack> context) {
        var source = context.getSource();
        var sender = source.getSender();
        var executor = source.getExecutor();

        if (!(executor instanceof Player player)) {
            if (executor == sender || (sender instanceof ConsoleCommandSender && executor == null))
                sender.sendMessage(messageService.notAPlayer());

            return 0;
        }

        var playerId = player.getUniqueId();
        var homeName = StringArgumentType.getString(context, "name");

        homeService.deleteHome(playerId, homeName).thenAccept(result -> {
            sender.sendMessage(switch (result) {
                case DeleteHomeResult.Deleted(var home) -> messageService.homeDeleted(playerId, home, player);
                case DeleteHomeResult.NotFound() -> messageService.homeNotFound(homeName);
            });
        });

        return Command.SINGLE_SUCCESS;
    }
}
