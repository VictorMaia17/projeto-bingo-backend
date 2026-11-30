package br.edu.ifce.bingo.events.domain;

import java.time.Instant;

public record GameWinnerDeclared(
        Instant occurredIn,
        String gameId
) {
}
