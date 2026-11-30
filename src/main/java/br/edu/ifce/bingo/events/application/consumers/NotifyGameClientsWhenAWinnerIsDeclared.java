package br.edu.ifce.bingo.events.application.consumers;

import br.edu.ifce.bingo.events.application.stream.GameEventStream;
import br.edu.ifce.bingo.events.domain.GameWinnerDeclared;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.stereotype.Component;

@Component
public class NotifyGameClientsWhenAWinnerIsDeclared {

    private final GameEventStream gameEventStream;

    public NotifyGameClientsWhenAWinnerIsDeclared(GameEventStream gameEventStream) {
        this.gameEventStream = gameEventStream;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void execute(GameWinnerDeclared event) {
        gameEventStream.publishWinner(event.gameId());
    }
}
