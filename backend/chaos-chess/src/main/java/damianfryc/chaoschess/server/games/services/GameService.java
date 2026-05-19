package damianfryc.chaoschess.server.games.services;

import damianfryc.chaoschess.core.Game;
import damianfryc.chaoschess.core.boards.BoardFactory;
import damianfryc.chaoschess.core.models.ActionResult;
import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.OfferRequest;
import damianfryc.chaoschess.core.models.Team;
import damianfryc.chaoschess.core.models.enums.OfferResult;
import damianfryc.chaoschess.server.games.dto.ActionRequest;
import damianfryc.chaoschess.server.games.dto.GameInfo;
import damianfryc.chaoschess.server.games.dto.GameStateValue;
import damianfryc.chaoschess.server.games.mappers.GameMapper;
import damianfryc.chaoschess.server.games.models.TeamNoTimeEvent;
import damianfryc.chaoschess.server.lobbies.dto.CreateGameResponse;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@AllArgsConstructor
public class GameService {
    private static final long GAME_TIME_DRAW_THRESHOLD_MILLIS = 7 * 24 * 60 * 60 * 1000L; // 7 days

    private final BoardFactory boardFactory;
    private final GameArchiverService gameArchiverService;
    private final Map<Long, Game> games = new ConcurrentHashMap<>();
    private final Map<Long, Long> archivedGamesToDelete = new ConcurrentHashMap<>();
    private final ApplicationEventPublisher publisher;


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

    public CreateGameResponse createGame(int gameTypeId, int boardSeed, List<List<Long>> playerTeams, long teamTimeMillis, String gameName) {

        List<Team> teams = new ArrayList<>(playerTeams.size());
        for (int i = 0; i < playerTeams.size(); i++) {
            List<Long> playersInTeam = List.copyOf(playerTeams.get(i));
            teams.add(new Team(i, playersInTeam, teamTimeMillis));
        }

        Board board = boardFactory.createFromId(gameTypeId, teams.size(), boardSeed);

        Game game = new Game(board, teams, gameName);
        long gameId = gameArchiverService.archiveNewGame(game);

        games.put(gameId, game);

        return new CreateGameResponse(gameId);
    }

    public ActionResult handleAction(long gameId, long playerId, ActionRequest action) {
        Game game = getGame(gameId);
        ActionResult result = action.piecePromotion().isEmpty()
                ? game.processMove(playerId, action.moveFrom(), action.moveTo())
                : game.processPromotion(playerId, action.piecePromotion());

        archiveIfOver(gameId, game);
        return result;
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
        OfferResult result = game.handleOffer(playerId, offerRequest);

        archiveIfOver(gameId, game);
        return result;
    }

    public int tickAllGames() {
        int teamsOutOfTime = 0;
        Map<Long, Game> gamesToArchive = new HashMap<>();
        for (Map.Entry<Long, Game> entry : games.entrySet()) {
            Game game = entry.getValue();
            boolean teamTimeEnded = game.getTimer().tick();
            if (teamTimeEnded) {
                gamesToArchive.put(entry.getKey(), game);
                publisher.publishEvent(new TeamNoTimeEvent(entry.getKey()));
                teamsOutOfTime++;
            }
        }

        for (Map.Entry<Long, Game> entry : gamesToArchive.entrySet()) {
            archiveIfOver(entry.getKey(), entry.getValue());
        }
        return teamsOutOfTime;
    }

    public int deleteOldArchivedGames() {
        int deletedCount = 0;
        long now = System.currentTimeMillis();
        for (Map.Entry<Long, Long> entry : archivedGamesToDelete.entrySet()) {
            if (entry.getValue() <= now) {
                games.remove(entry.getKey());
                archivedGamesToDelete.remove(entry.getKey());
                deletedCount++;
            }
        }
        return deletedCount;
    }

    public int drawOldGames() {
        int drawnGamesCount = 0;
        for (Map.Entry<Long, Game> entry : games.entrySet()) {
            Game game = entry.getValue();
            if (game.getState() == Game.State.RUNNING
                    && game.getTimer().getElapsedTimeMillis() > GAME_TIME_DRAW_THRESHOLD_MILLIS) {
                game.forceDraw();
                archiveIfOver(entry.getKey(), game);
                drawnGamesCount++;
            }
        }
        return drawnGamesCount;
    }

    public ActionResult getLastTurnActionResult(long gameId) {
        Game game = getGame(gameId);
        return game.getLastTurnActionResult();
    }

    private boolean archiveIfOver(long gameId, Game game) {
        if (game.getState() == Game.State.OVER) {
            gameArchiverService.archiveEndedGame(gameId, game);
            // schedule for deletion in 5 minutes
            archivedGamesToDelete.put(gameId, System.currentTimeMillis() + 5 * 60 * 1000L);
            return true;
        }
        return false;
    }
}
