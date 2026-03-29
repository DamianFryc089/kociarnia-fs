package damianfryc.chaoschess.server.games.services;

import damianfryc.chaoschess.core.boards.BoardFactory;
import damianfryc.chaoschess.core.models.*;
import damianfryc.chaoschess.server.games.dto.*;
import damianfryc.chaoschess.server.games.mappers.GameMapper;
import damianfryc.chaoschess.server.games.models.ChessGameEntity;
import damianfryc.chaoschess.server.games.models.ChessTeamEntity;
import damianfryc.chaoschess.server.games.models.GameStateChangesEntity;
import damianfryc.chaoschess.server.games.models.TurnOrderEntryEntry;
import damianfryc.chaoschess.server.games.repositories.ChessGameRepository;
import damianfryc.chaoschess.server.lobbies.dto.CreateGameResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@AllArgsConstructor
public class GameService {

    private final BoardFactory boardFactory;
    private final Map<Long, Game> games = new ConcurrentHashMap<>();
    private final ChessGameRepository chessGameRepository;
    private static final ObjectMapper objectMapper = new ObjectMapper();


    private Game getGame(long gameId) {
        Game game = games.get(gameId);
        if (game == null) throw new IllegalArgumentException("Game not found");
        return game;
    }

    public GameInfo getGameInfo(long gameId) {
        Game game = getGame(gameId);
        return GameMapper.toInfoDto(game);
    }

    public GameStateValue getGameState(long gameId) {
        Game game = getGame(gameId);
        return GameMapper.toStateDto(game);
    }

    public CreateGameResponse createGame(int gameTypeId, int boardSeed, List<List<Long>> playerTeams, String gameName) {

        List<Team> teams = new ArrayList<>(playerTeams.size());
        for (int i = 0; i < playerTeams.size(); i++) {
            List<Long> playersInTeam = List.copyOf(playerTeams.get(i));
            teams.add(new Team(i, playersInTeam));
        }

        Board board = boardFactory.createFromId(gameTypeId, teams.size(), boardSeed);

        Game game = new Game(board, teams, gameName);
        long gameId = archiveNewGame(game);

        games.put(gameId, game);

        return new CreateGameResponse(gameId);
    }

    public void removeGame(long gameId) {
        games.remove(gameId);
    }


    public ActionResult handleAction(long gameId, long playerId, ActionRequest action) {
        Game game = getGame(gameId);
        return action.piecePromotion().isEmpty() ?
                game.processMove(playerId, action.moveFrom(), action.moveTo()) :
                game.processPromotion(playerId, action.piecePromotion());
    }

    public GameOutcome getGameOutcome(long gameId) {
        Game game = getGame(gameId);
        List<Integer> teamsLostThisTurn = game.getTeamsLostThisTurn();
        List<Integer> teamsWon = game.getTeamsWon();
        List<Integer> teamsDrew = game.getTeamsDrew();
        boolean gameFinished = !teamsWon.isEmpty() || !teamsDrew.isEmpty();
        if (gameFinished) archiveEndedGame(gameId, game);
        return new GameOutcome(teamsLostThisTurn, teamsWon, teamsDrew, gameFinished);
    }

    public List<Integer> getPlayerTeamIds(long gameId, long playerId) {
        Game game = getGame(gameId);
        return game.getPlayerTeamIds(playerId);
    }

    public boolean gameExists(long gameId) {
        return games.containsKey(gameId);
    }

    public OfferResult handleOfferRequest(long gameId, long playerId, OfferRequest offerRequest) {
        Game game = getGame(gameId);
        return game.handleOffer(playerId, offerRequest);
    }

    private long archiveNewGame(Game game) {
        ChessGameEntity gameEntity = new ChessGameEntity();
        gameEntity.setName(game.name);
        gameEntity.setBoardId(game.board.getId());
        gameEntity.setBoardSeed(game.board.getSeed());
        gameEntity.setStartedAt(Instant.now());

        List<TurnOrderEntryEntry> turnOrderEntryEntries = GameMapper.toEntries(game.getTurnOrder());
        gameEntity.setTurnOrderEntity(turnOrderEntryEntries);

        List<ChessTeamEntity> teamsEntity = GameMapper.toEntries(game.teams, gameEntity);
        gameEntity.setTeamsEntity(teamsEntity);

        chessGameRepository.save(gameEntity);
        return gameEntity.getId();
    }


    public ChessGameEntity getArchivedGame(long gameId) {
        return chessGameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Archived game not found"));
    }

    private void archiveEndedGame(long gameId, Game game) {
        ChessGameEntity gameEntity = getArchivedGame(gameId);
        gameEntity.setFinishedAt(Instant.now());

        List<ChessTeamEntity> teamsEntity = GameMapper.toEntries(game.teams, gameEntity);
        gameEntity.setTeamsEntity(teamsEntity);

        GameStateChangesEntity gameStateChangesEntity = new GameStateChangesEntity();
        gameStateChangesEntity.setData(objectMapper.writeValueAsString(game.getChangeHistory()));

        gameEntity.setStateChanges(gameStateChangesEntity);

        chessGameRepository.save(gameEntity);
    }

    public ArchivedGameDataRespond getArchivedGameData(long gameId) {
        if (games.get(gameId) != null)
            throw new RuntimeException("Game isn't over yes");

        ChessGameEntity gameEntity = getArchivedGame(gameId);
        return GameMapper.toDto(gameEntity);
    }
}
