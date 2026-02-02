package net.tzimom.homes.results;

import net.tzimom.homes.models.Home;

public sealed interface SetHomeResult {
    public record Created() implements SetHomeResult {
    }

    public record Replaced(Home oldHome) implements SetHomeResult {
    }

    public record LimitReached(int limit) implements SetHomeResult {
    }
}
