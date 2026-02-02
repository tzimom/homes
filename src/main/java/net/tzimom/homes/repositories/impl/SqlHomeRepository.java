package net.tzimom.homes.repositories.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import org.bukkit.Bukkit;
import org.bukkit.Location;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import net.tzimom.homes.models.Home;
import net.tzimom.homes.repositories.HomeRepository;

public class SqlHomeRepository implements HomeRepository {
    private HikariDataSource dataSource;

    public SqlHomeRepository(Path dataFolder) {
        try {
            Files.createDirectories(dataFolder);
        } catch (IOException exception) {
            throw new RuntimeException("Could not create data folder: " + dataFolder, exception);
        }

        var config = new HikariConfig();

        config.setJdbcUrl("jdbc:sqlite:" + dataFolder.resolve("homes.db"));
        config.setPoolName("Homes-Hikari-Pool");
        config.setMaximumPoolSize(4);

        dataSource = new HikariDataSource(config);
    }

    @Override
    public void initialize() {
        var sql = "CREATE TABLE IF NOT EXISTS homes ("
                + "playerId VARCHAR(36) NOT NULL, name VARCHAR(64) NOT NULL COLLATE NOCASE, "
                + "world VARCHAR(128) NOT NULL, x DOUBLE NOT NULL, y DOUBLE NOT NULL, z DOUBLE NOT NULL, "
                + "yaw FLOAT NOT NULL, pitch FLOAT NOT NULL, PRIMARY KEY (playerId, name))";

        try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(sql)) {
            statement.execute();
        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }

    private Home mapToHome(ResultSet resultSet) throws SQLException {
        var world = Bukkit.getWorld(resultSet.getString("world"));
        var location = new Location(world, resultSet.getDouble("x"), resultSet.getDouble("y"), resultSet.getDouble("z"),
                resultSet.getFloat("yaw"), resultSet.getFloat("pitch"));

        return new Home(resultSet.getString("name"), location);
    }

    @Override
    public CompletableFuture<Collection<Home>> find(UUID playerId) {
        var sql = "SELECT * FROM homes WHERE playerId = ?";

        return CompletableFuture.supplyAsync(() -> {
            var homes = new ArrayList<Home>();

            try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(sql)) {
                statement.setString(1, playerId.toString());
                var result = statement.executeQuery();

                while (result.next())
                    homes.add(mapToHome(result));
            } catch (SQLException exception) {
                throw new CompletionException(exception);
            }

            return homes;
        });
    }

    @Override
    public CompletableFuture<Integer> count(UUID playerId) {
        var sql = "SELECT COUNT(*) as count FROM homes WHERE playerId = ?";

        return CompletableFuture.supplyAsync(() -> {
            try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(sql)) {
                statement.setString(1, playerId.toString());
                var result = statement.executeQuery();

                return result.next() ? result.getInt("count") : 0;
            } catch (SQLException exception) {
                throw new CompletionException(exception);
            }
        });
    }

    @Override
    public CompletableFuture<Optional<Home>> find(UUID playerId, String homeName) {
        var sql = "SELECT * FROM homes WHERE playerId = ? AND name = ?";

        return CompletableFuture.supplyAsync(() -> {
            try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(sql)) {
                statement.setString(1, playerId.toString());
                statement.setString(2, homeName);
                var result = statement.executeQuery();

                return result.next() ? Optional.of(mapToHome(result)) : Optional.empty();
            } catch (SQLException exception) {
                throw new CompletionException(exception);
            }
        });
    }

    @Override
    public CompletableFuture<Optional<Home>> save(UUID playerId, Home home) {
        var sql = "INSERT OR REPLACE INTO homes (playerId, name, world, x, y, z, yaw, pitch) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        return find(playerId, home.name()).thenApply(oldHome -> {
            try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(sql)) {
                var location = home.location();

                statement.setString(1, playerId.toString());
                statement.setString(2, home.name());
                statement.setString(3, location.getWorld().getName());
                statement.setDouble(4, location.getX());
                statement.setDouble(5, location.getY());
                statement.setDouble(6, location.getZ());
                statement.setFloat(7, location.getYaw());
                statement.setFloat(8, location.getPitch());
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new CompletionException(exception);
            }

            return oldHome;
        });
    }

    @Override
    public CompletableFuture<Optional<Home>> delete(UUID playerId, String homeName) {
        var sql = "DELETE FROM homes WHERE playerId = ? AND name = ?";

        return find(playerId, homeName).thenApply(home -> {
            if (home.isEmpty())
                return home;

            try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(sql)) {
                statement.setString(1, playerId.toString());
                statement.setString(2, home.get().name());
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new CompletionException(exception);
            }

            return home;
        });
    }

    @Override
    public CompletableFuture<Optional<Home>> rename(UUID playerId, String oldName, String newName) {
        var sql = "UPDATE homes SET name = ? WHERE playerId = ? AND name = ?";

        return find(playerId, oldName).thenApply(home -> {
            if (home.isEmpty())
                return home;

            try (var connection = dataSource.getConnection(); var statement = connection.prepareStatement(sql)) {
                statement.setString(1, newName);
                statement.setString(2, playerId.toString());
                statement.setString(3, home.get().name());
                statement.executeUpdate();
            } catch (SQLException exception) {
                throw new CompletionException(exception);
            }

            return home;
        });
    }
}
