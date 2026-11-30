package br.edu.ifce.bingo.games.domain.usecases.generate_draw_number;

import br.edu.ifce.bingo.events.domain.DrawNumberGenerated;
import br.edu.ifce.bingo.games.infra.repository.IGenerateDrawNumberRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Instant;

@Component
public class GenerateDrawNumberUseCase implements IGenerateDrawNumberUseCase {

    private static final int MAX_NUMBERS = 75;

    private final ApplicationEventPublisher publisher;
    private final IGenerateDrawNumberRepository generateDrawNumberRepository;
    private final SecureRandom random = new SecureRandom();

    public GenerateDrawNumberUseCase(
            ApplicationEventPublisher publisher,
            IGenerateDrawNumberRepository generateDrawNumberRepository
    ) {
        this.publisher = publisher;
        this.generateDrawNumberRepository = generateDrawNumberRepository;
    }

    @Override
    public void execute(GenerateDrawNumberInput input) {
        final var gameId = input.gameId();
        var game = generateDrawNumberRepository
                .findGameByGameId(gameId)
                .orElseThrow(() -> new IllegalArgumentException("O jogo com id '%s' não existe!".formatted(gameId)));

        while (true) {
            if (Boolean.TRUE.equals(game.hasWinner())) {
                throw new IllegalStateException("Este jogo já foi finalizado!");
            }
            if (game.numbers().size() >= MAX_NUMBERS) {
                throw new IllegalStateException("Todos os números deste jogo já foram sorteados.");
            }

            var number = random.nextInt(MAX_NUMBERS) + 1;
            while (game.numbers().containsKey(number)) {
                number = random.nextInt(MAX_NUMBERS) + 1;
            }

            if (generateDrawNumberRepository.addNumber(gameId, number)) {
                final var updatedGame = generateDrawNumberRepository.findGameByGameId(gameId)
                        .orElseThrow(() -> new IllegalStateException("O jogo desapareceu durante o sorteio."));
                publisher.publishEvent(
                        new DrawNumberGenerated(
                                Instant.now(),
                                gameId,
                                number,
                                updatedGame.numbers()
                        )
                );
                return;
            }

            game = generateDrawNumberRepository.findGameByGameId(gameId)
                    .orElseThrow(() -> new IllegalArgumentException("O jogo com id '%s' não existe!".formatted(gameId)));
        }
    }

}
