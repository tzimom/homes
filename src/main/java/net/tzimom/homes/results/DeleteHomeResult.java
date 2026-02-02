package net.tzimom.homes.results;

import net.tzimom.homes.models.Home;

public sealed interface DeleteHomeResult {
    public record Deleted(Home oldHome) implements DeleteHomeResult {
    }

    public record NotFound() implements DeleteHomeResult {
    }
}
