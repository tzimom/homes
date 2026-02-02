package net.tzimom.homes.config.services.impl;

import org.bukkit.plugin.Plugin;

import net.tzimom.homes.config.HomesConfig;
import net.tzimom.homes.config.services.ConfigService;

public class ConfigServiceImpl implements ConfigService {
    private final Plugin plugin;

    private HomesConfig config;

    public ConfigServiceImpl(Plugin plugin) {
        this.plugin = plugin;
    }

	@Override
	public void reload() {
        plugin.reloadConfig();

        var rawConfig = plugin.getConfig();
        var rawHomeLimit = rawConfig.getInt("home_limit");
        var homeLimit = rawHomeLimit < 0 ? null : rawHomeLimit;

        config = new HomesConfig(homeLimit);
	}

	@Override
	public HomesConfig config() {
        return config;
	}
}
