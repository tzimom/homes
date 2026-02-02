package net.tzimom.homes.repositories;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import net.tzimom.homes.models.Home;

public interface HomeRepository {
    void initialize();

    CompletableFuture<Collection<Home>> find(UUID playerId);
    CompletableFuture<Integer> count(UUID playerId);

    CompletableFuture<Optional<Home>> find(UUID playerId, String homeName);
    CompletableFuture<Optional<Home>> save(UUID playerId, Home home);
    CompletableFuture<Optional<Home>> delete(UUID playerId, String homeName);
    CompletableFuture<Optional<Home>> rename(UUID playerId, String oldName, String newName);
}
