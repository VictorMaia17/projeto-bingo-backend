package br.edu.ifce.bingo.events.application.stream;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GameEventStream {

    private final ConcurrentHashMap<String, Set<SseEmitter>> emittersByGame = new ConcurrentHashMap<>();

    public SseEmitter subscribe(String gameId) {
        final var emitter = new SseEmitter(0L);
        emittersByGame.compute(gameId, (id, emitters) -> {
            final var gameEmitters = emitters == null ? ConcurrentHashMap.<SseEmitter>newKeySet() : emitters;
            gameEmitters.add(emitter);
            return gameEmitters;
        });
        emitter.onCompletion(() -> remove(gameId, emitter));
        emitter.onTimeout(() -> remove(gameId, emitter));
        emitter.onError(error -> remove(gameId, emitter));
        return emitter;
    }

    public void publishDrawNumber(String gameId, DrawNumberNotification notification) {
        publish(gameId, "sorted-number", notification);
    }

    public void publishWinner(String gameId) {
        publish(gameId, "winner-declared", new WinnerNotification(gameId, true));
    }

    private void publish(String gameId, String eventName, Object data) {
        final var gameEmitters = emittersByGame.get(gameId);
        if (gameEmitters == null) {
            return;
        }

        for (final var emitter : List.copyOf(gameEmitters)) {
            try {
                emitter.send(SseEmitter.event().name(eventName).data(data));
            } catch (IOException exception) {
                remove(gameId, emitter);
                emitter.completeWithError(exception);
            }
        }
    }

    private void remove(String gameId, SseEmitter emitter) {
        emittersByGame.computeIfPresent(gameId, (id, emitters) -> {
            emitters.remove(emitter);
            return emitters.isEmpty() ? null : emitters;
        });
    }

    public record DrawNumberNotification(String gameId, int number, List<Integer> numbers) {
    }

    public record WinnerNotification(String gameId, boolean hasWinner) {
    }
}
