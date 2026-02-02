package net.tzimom.homes.results;

public sealed interface RenameHomeResult {
    public record Renamed(String oldName) implements RenameHomeResult {
    }

    public record NotFound() implements RenameHomeResult {
    }
}
