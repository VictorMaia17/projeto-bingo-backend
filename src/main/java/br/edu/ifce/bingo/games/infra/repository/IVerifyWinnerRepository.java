package br.edu.ifce.bingo.games.infra.repository;

import br.edu.ifce.bingo.games.domain.models.SheetEntity;

import java.util.List;

public interface IVerifyWinnerRepository {

    List<SheetEntity> findSheetByGameId(String gameId);
    boolean updateGameByIdToWinnerTrue(String gameId);
    void updateSheetsToWinnerTrue(String gameId, List<String> hashes);

}
