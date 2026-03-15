package damianfryc.chaoschess.core.rules;

import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.Team;
import damianfryc.chaoschess.core.pieces.Piece;

import java.util.ArrayList;
import java.util.List;

public class NoPiecesEndDetector implements EndDetector {
    public boolean evaluateTeamStatuses(Board board, List<Team> teams) {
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

        boolean change = false;
        for (int i = 0; i < pieceExist.length; i++) {
            Team team = teams.get(i);
            if (!pieceExist[i] && team.getStatus() == Team.Status.PLAYING) {
                team.setStatus(Team.Status.LOST);
                change = true;
            }
        }
        if (change) {
            List<Team> winning = new ArrayList<>();
            for (Team team : teams)
                if (team.getStatus() == Team.Status.PLAYING)
                    winning.add(team);
            if (winning.size() == 1)
                winning.getFirst().setStatus(Team.Status.WON);
        }
        return change;
    }
}
