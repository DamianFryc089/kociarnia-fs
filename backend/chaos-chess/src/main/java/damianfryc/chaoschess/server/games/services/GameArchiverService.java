package damianfryc.chaoschess.server.games.services;

import damianfryc.chaoschess.core.Game;
import damianfryc.chaoschess.server.games.dto.ArchivedGameDataRespond;
import damianfryc.chaoschess.server.games.mappers.GameMapper;
import damianfryc.chaoschess.server.games.models.ChessGameEntity;
import damianfryc.chaoschess.server.games.models.ChessTeamEntity;
import damianfryc.chaoschess.server.games.models.GameStateChangesEntity;
import damianfryc.chaoschess.server.games.models.TurnOrderEntryEntry;
import damianfryc.chaoschess.server.games.repositories.ChessGameRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class GameArchiverService {

    private final ChessGameRepository chessGameRepository;
    private static final ObjectMapper objectMapper = new ObjectMapper();


    private ChessGameEntity getArchivedGame(long gameId) {
        return chessGameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Archived game not found"));
    }

    public ArchivedGameDataRespond getArchivedGameData(long gameId) {
        ChessGameEntity gameEntity = getArchivedGame(gameId);
        return GameMapper.toDto(gameEntity);
    }

    public long archiveNewGame(Game game) {
        ChessGameEntity gameEntity = new ChessGameEntity();
        gameEntity.setName(game.getName());
        gameEntity.setBoardId(game.board.getId());
        gameEntity.setBoardSeed(game.board.getSeed());
        gameEntity.setTeamTimeMillis(game.getTimer().getInitialTeamTimeMillis());
        gameEntity.setStartedAt(Instant.now());

        List<TurnOrderEntryEntry> turnOrderEntryEntries = GameMapper.toEntries(game.getTurnOrderCopy());
        gameEntity.setTurnOrderEntity(turnOrderEntryEntries);

        List<ChessTeamEntity> teamsEntity = GameMapper.toEntries(game.getTeamsCopy(), gameEntity);
        gameEntity.setTeamsEntity(teamsEntity);

        chessGameRepository.save(gameEntity);
        return gameEntity.getId();
    }

    public void archiveEndedGame(long gameId, Game game) {
        ChessGameEntity gameEntity = getArchivedGame(gameId);
        gameEntity.setFinishedAt(Instant.now());

        List<ChessTeamEntity> teamsEntity = GameMapper.toEntries(game.getTeamsCopy(), gameEntity);
        gameEntity.setTeamsEntity(teamsEntity);

        GameStateChangesEntity gameStateChangesEntity = new GameStateChangesEntity();
        gameStateChangesEntity.setData(objectMapper.writeValueAsString(game.getChangeHistoryCopy()));

        gameEntity.setStateChanges(gameStateChangesEntity);

        chessGameRepository.save(gameEntity);
    }

}

