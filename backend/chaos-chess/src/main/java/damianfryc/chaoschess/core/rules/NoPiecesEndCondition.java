package damianfryc.chaoschess.core.rules;

import damianfryc.chaoschess.core.GameContext;
import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.Team;
import damianfryc.chaoschess.core.pieces.Piece;

import java.util.List;

public class NoPiecesEndCondition extends EndCondition {
    public NoPiecesEndCondition(GameContext context) {
        super(context);
    }

    public boolean evaluate(Board board) {
        List<Team> teams = ctx.getTeams();
        for (Team team : teams)
            team.clearStatusChange();

        boolean[] pieceExist = new boolean[teams.size()];
        for (int i = 0; i < board.getWidth(); i++) {
            for (int j = 0; j < board.getHeight(); j++) {
                Piece piece = board.getPieceAtPosition(new int[]{i, j});
                if (piece != null)
                    pieceExist[piece.getTeamId()] = true;
            }
        }

        boolean gameEnded = false;
        for (int i = 0; i < pieceExist.length; i++) {
            Team team = teams.get(i);
            if (!pieceExist[i] && team.getStatus() == Team.Status.PLAYING) {
                gameEnded = ctx.applyTeamStatusChange(team.getId(), Team.Status.LOST);
            }
        }
        return gameEnded;
    }
}
