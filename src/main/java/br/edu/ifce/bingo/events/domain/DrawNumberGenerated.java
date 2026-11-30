package br.edu.ifce.bingo.events.domain;

import java.time.Instant;
import java.util.Map;

public record DrawNumberGenerated(
        Instant occurredIn,
        String gameId,
        int number,
        Map<Integer, Boolean> numbers
) {
    public DrawNumberGenerated {
        numbers = Map.copyOf(numbers);
    }
}
