package net.tzimom.homes.services;

import net.tzimom.homes.utils.PluginCommand;

public interface CommandService {
    void registerCommands(PluginCommand... commands);
}
