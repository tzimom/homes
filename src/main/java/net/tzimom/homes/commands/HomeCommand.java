package net.tzimom.homes.commands;

import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.tzimom.homes.results.TeleportHomeResult;
import net.tzimom.homes.services.HomeService;
import net.tzimom.homes.services.MessageService;
import net.tzimom.homes.utils.PluginCommand;

public class HomeCommand implements PluginCommand {
    private final HomeService homeService;
    private final MessageService messageService;

    public HomeCommand(HomeService homeService, MessageService messageService) {
        this.homeService = homeService;
        this.messageService = messageService;
    }

    @Override
    public LiteralCommandNode<CommandSourceStack> createCommand() {
        return Commands.literal("home").then(Commands
                .argument("name", StringArgumentType.word())
                .suggests(homeService::suggestHomeNames)
                .executes(this::teleportToHome)).build();
    }

    private int teleportToHome(CommandContext<CommandSourceStack> context) {
        var source = context.getSource();
        var sender = source.getSender();
        var executor = source.getExecutor();

        if (!(executor instanceof Player player)) {
            if (executor == sender || (sender instanceof ConsoleCommandSender && executor == null))
                sender.sendMessage(messageService.notAPlayer());

            return 0;
        }

        var homeName = StringArgumentType.getString(context, "name");

        homeService.teleportToHome(player, homeName).thenAccept(result -> {
            switch (result) {
                case TeleportHomeResult.NotFound() -> sender.sendMessage(messageService.homeNotFound(homeName));
                default -> {}
            }
        });

        return Command.SINGLE_SUCCESS;
    }
}
