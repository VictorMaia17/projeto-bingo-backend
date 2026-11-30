package br.edu.ifce.bingo.games.domain.usecases.verify_wineer;

import br.edu.ifce.bingo.games.domain.models.SheetEntity;
import br.edu.ifce.bingo.events.domain.GameWinnerDeclared;
import br.edu.ifce.bingo.games.infra.repository.IVerifyWinnerRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;

@Component
public class VerifyWinnerUseCase implements IVerifyWinnerUseCase {

    private final IVerifyWinnerRepository verifyWinnerRepository;
    private final ApplicationEventPublisher publisher;

    public VerifyWinnerUseCase(
            IVerifyWinnerRepository verifyWinnerRepository,
            ApplicationEventPublisher publisher
    ) {
        this.verifyWinnerRepository = verifyWinnerRepository;
        this.publisher = publisher;
    }

    @Transactional
    @Override
    public void execute(String gameId, Map<Integer, Boolean> numbers) {
        if (numbers.size() < 24) {
            return;
        }
        final var sheets = verifyWinnerRepository.findSheetByGameId(gameId);
        final var listWinnerSheets = new ArrayList<String>();
        for (var sheet : sheets) {
            boolean winner = true;
            for (var n : sheet.numbers()) {
                if (!numbers.containsKey(n)) {
                    winner = false;
                    break;
                }
            }
            if (winner) {
                listWinnerSheets.add(sheet.hash());
            }
        }
        if (!listWinnerSheets.isEmpty()) {
            verifyWinnerRepository.updateSheetsToWinnerTrue(gameId, listWinnerSheets);
            if (verifyWinnerRepository.updateGameByIdToWinnerTrue(gameId)) {
                publisher.publishEvent(new GameWinnerDeclared(Instant.now(), gameId));
            }
        }
    }

}
