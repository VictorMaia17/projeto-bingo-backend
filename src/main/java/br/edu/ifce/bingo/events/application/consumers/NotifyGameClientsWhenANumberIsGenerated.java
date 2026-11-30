package br.edu.ifce.bingo.events.application.consumers;

import br.edu.ifce.bingo.events.application.stream.GameEventStream;
import br.edu.ifce.bingo.events.domain.DrawNumberGenerated;
import org.springframework.core.annotation.Order;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class NotifyGameClientsWhenANumberIsGenerated {

    private final GameEventStream gameEventStream;

    public NotifyGameClientsWhenANumberIsGenerated(GameEventStream gameEventStream) {
        this.gameEventStream = gameEventStream;
    }

    @EventListener
    public void execute(DrawNumberGenerated event) {
        final var numbers = event.numbers().keySet().stream().sorted().toList();
        gameEventStream.publishDrawNumber(
                event.gameId(),
                new GameEventStream.DrawNumberNotification(event.gameId(), event.number(), numbers)
        );
    }
}
