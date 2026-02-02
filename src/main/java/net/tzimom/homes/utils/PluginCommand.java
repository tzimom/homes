package net.tzimom.homes.utils;

import com.mojang.brigadier.tree.LiteralCommandNode;

import io.papermc.paper.command.brigadier.CommandSourceStack;

public interface PluginCommand {
    LiteralCommandNode<CommandSourceStack> createCommand();
}
