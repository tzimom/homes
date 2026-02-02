package net.tzimom.homes.services.impl;

import java.util.Arrays;

import org.bukkit.plugin.java.JavaPlugin;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.tzimom.homes.services.CommandService;
import net.tzimom.homes.utils.PluginCommand;

public class CommandServiceImpl implements CommandService {
    private final JavaPlugin plugin;

    public CommandServiceImpl(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void registerCommands(PluginCommand... commands) {
        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            var registrar = event.registrar();

            Arrays.stream(commands).map(PluginCommand::createCommand).forEach(registrar::register);
        });
    }
}
