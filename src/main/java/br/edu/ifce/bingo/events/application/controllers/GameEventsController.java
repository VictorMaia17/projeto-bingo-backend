package br.edu.ifce.bingo.events.application.controllers;

import br.edu.ifce.bingo.events.application.stream.GameEventStream;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/games/{gameId}/events")
@CrossOrigin("*")
public class GameEventsController {

    private final GameEventStream gameEventStream;

    public GameEventsController(GameEventStream gameEventStream) {
        this.gameEventStream = gameEventStream;
    }

    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter events(@PathVariable String gameId) {
        return gameEventStream.subscribe(gameId);
    }
}
