package damianfryc.chaoschess.core.rules;

import damianfryc.chaoschess.core.GameContext;
import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.Team;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.movesets.PieceMoveset;

import java.util.List;
import java.util.Objects;

public class NoSpecificPieceEndCondition extends EndCondition {
    private final PieceMoveset pieceMoveset;

    public NoSpecificPieceEndCondition(GameContext context, PieceMoveset pieceMoveset) {
        super(context);
        this.pieceMoveset = pieceMoveset;
    }

    public boolean evaluate(Board board) {
        List<Team> teams = ctx.getTeams();

        for (Team team : teams)
            team.clearStatusChange();

        boolean[] kingExists = new boolean[teams.size()];
        for (int i = 0; i < board.getWidth(); i++) {
            for (int j = 0; j < board.getHeight(); j++) {
                Piece piece = board.getPieceAtPosition(new int[]{i, j});
                if (piece != null && Objects.equals(piece.getType(), pieceMoveset.getType()))
                    kingExists[piece.getTeamId()] = true;
            }
        }

        boolean gameEnded = false;
        for (int i = 0; i < kingExists.length; i++) {
            Team team = teams.get(i);
            if (!kingExists[i] && team.getStatus() == Team.Status.PLAYING) {
                gameEnded = ctx.applyTeamStatusChange(team.getId(), Team.Status.LOST);
            }
        }
        return gameEnded;
    }
}
