package net.tzimom.homes;

import org.bukkit.plugin.java.JavaPlugin;

import net.tzimom.homes.commands.HomeCommand;
import net.tzimom.homes.commands.HomesCommand;
import net.tzimom.homes.config.services.ConfigService;
import net.tzimom.homes.config.services.impl.ConfigServiceImpl;
import net.tzimom.homes.repositories.HomeRepository;
import net.tzimom.homes.repositories.impl.SqlHomeRepository;
import net.tzimom.homes.services.CommandService;
import net.tzimom.homes.services.HomeService;
import net.tzimom.homes.services.MessageService;
import net.tzimom.homes.services.impl.CommandServiceImpl;
import net.tzimom.homes.services.impl.HomeServiceImpl;
import net.tzimom.homes.services.impl.MessageServiceImpl;
import net.tzimom.homes.utils.PluginCommand;

public class HomesPlugin extends JavaPlugin {
    private final ConfigService configService = new ConfigServiceImpl(this);

    private final HomeRepository homeRepository = new SqlHomeRepository(getDataPath());

    private final HomeService homeService = new HomeServiceImpl(this, configService, homeRepository);
    private final MessageService messageService = new MessageServiceImpl(homeService);
    private final CommandService commandService = new CommandServiceImpl(this);

    private final PluginCommand[] commands = {
        new HomeCommand(homeService, messageService),
        new HomesCommand(configService, homeService, messageService),
    };

    @Override
    public void onLoad() {
        saveDefaultConfig();
        configService.reload();

        homeRepository.initialize();
    }

    @Override
    public void onEnable() {
        commandService.registerCommands(commands);
    }
}
