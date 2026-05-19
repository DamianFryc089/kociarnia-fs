package damianfryc.chaoschess.server.games.mappers;

import damianfryc.chaoschess.core.Game;
import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.Team;
import damianfryc.chaoschess.core.models.TurnOrderEntry;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.server.games.dto.ArchivedGameDataRespond;
import damianfryc.chaoschess.server.games.dto.GameInfo;
import damianfryc.chaoschess.server.games.dto.GameStateValue;
import damianfryc.chaoschess.server.games.dto.TeamInfo;
import damianfryc.chaoschess.server.games.models.ChessGameEntity;
import damianfryc.chaoschess.server.games.models.ChessTeamEntity;
import damianfryc.chaoschess.server.games.models.TurnOrderEntryEntry;

import java.util.List;

public class GameMapper {

    private GameMapper() {
    }

    public static GameStateValue toStateDto(Game game) {
        Board board = game.board;
        int width = board.getWidth();
        int height = board.getHeight();

        String[][] boardView = new String[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Piece piece = board.getPieceAtPosition(new int[]{x, y});
                if (piece != null) boardView[x][y] = piece.getType() + "_" + piece.getTeamId();
                else boardView[x][y] = null;
            }
        }

        return new GameStateValue(
                game.getState(),
                getDtoList(game.getTeamsCopy()),
                game.getTurnOrderCopy(),
                game.getTurn(),
                game.getTurnIndex(),
                boardView
        );
    }

    public static GameInfo toInfoDto(Game game) {
        return new GameInfo(
                game.getName(),
                game.board.getId(),
                game.board.getSeed()
        );
    }

    public static List<TeamInfo> getDtoList(List<Team> teams) {
        return teams.stream()
                .map(team -> new TeamInfo(team.getStatus(), team.getId(), team.getPlayers(), team.getRemainingTimeMillis()))
                .toList();
    }

    public static List<TurnOrderEntryEntry> toEntries(List<TurnOrderEntry> turnOrderEntries) {
        return turnOrderEntries.stream()
                .map(turnOrderEntry ->
                        new TurnOrderEntryEntry(
                                turnOrderEntry.playerId, turnOrderEntry.teamId
                        ))
                .toList();
    }

    public static List<ChessTeamEntity> toEntries(List<Team> teams, ChessGameEntity gameEntity) {
        return teams.stream().map(team -> {
                    ChessTeamEntity teamEntity = new ChessTeamEntity();
                    teamEntity.setGameEntity(gameEntity);
                    teamEntity.setTeamIndex(team.getId());
                    teamEntity.setStatus(team.getStatus());
                    teamEntity.setPlayers(team.getPlayers());
                    teamEntity.setRemainingTimeMillis(team.getRemainingTimeMillis());
                    return teamEntity;
                })
                .toList();
    }

    public static ArchivedGameDataRespond toDto(ChessGameEntity gameEntity){
        return new ArchivedGameDataRespond(
                gameEntity.getId(),
                gameEntity.getName(),
                gameEntity.getBoardId(),
                gameEntity.getBoardSeed(),
                gameEntity.getStartedAt(),
                gameEntity.getFinishedAt(),
                toTeamInfoList(gameEntity.getTeamsEntity()),
                toTurnOrderEntries(gameEntity.getTurnOrderEntity())
        );
    }

    private static List<TeamInfo> toTeamInfoList(List<ChessTeamEntity> teamsEntity) {
        return teamsEntity.stream()
                .map(team -> new TeamInfo(
                        team.getStatus(),
                        team.getTeamIndex(),
                        team.getPlayers(),
                        team.getRemainingTimeMillis()
                ))
                .toList();
    }

    private static List<TurnOrderEntry> toTurnOrderEntries(List<TurnOrderEntryEntry> turnOrderEntryEntries) {
        return turnOrderEntryEntries.stream()
                .map(entry -> new TurnOrderEntry(entry.getPlayerId(), entry.getTeamId(), false))
                .toList();
    }
}
