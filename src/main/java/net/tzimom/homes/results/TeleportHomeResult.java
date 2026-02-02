package net.tzimom.homes.results;

public sealed interface TeleportHomeResult {
    public record Success() implements TeleportHomeResult {
    }

    public record NotFound() implements TeleportHomeResult {
    }
}
