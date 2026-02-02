package net.tzimom.homes.config.services;

import net.tzimom.homes.config.HomesConfig;

public interface ConfigService {
    HomesConfig config();

    void reload();
}
