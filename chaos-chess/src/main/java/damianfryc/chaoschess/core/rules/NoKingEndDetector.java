package damianfryc.chaoschess.core.rules;

import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.StateChange;
import damianfryc.chaoschess.core.models.Team;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.movesets.KingMoveset;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class NoKingEndDetector implements EndDetector {
    public boolean evaluateTeamStatuses(Board board, List<Team> teams, List<StateChange> changes, int turn) {
        for (Team team : teams)
            team.clearStatusChange();

        boolean[] kingExist = new boolean[teams.size()];
        for (int i = 0; i < board.getWidth(); i++) {
            for (int j = 0; j < board.getHeight(); j++) {
                Piece piece = board.getPieceAtPosition(new int[]{i, j});
                if (piece != null && Objects.equals(piece.getType(), KingMoveset.TYPE))
                    kingExist[piece.getTeamId()] = true;
            }
        }

        boolean change = false;
        for (int i = 0; i < kingExist.length; i++) {
            Team team = teams.get(i);
            if (!kingExist[i] && team.getStatus() == Team.Status.PLAYING) {
                StateChange stateChange = new StateChange(team.getId(), team.getStatus(), Team.Status.LOST);
                stateChange.setTurn(turn);
                changes.add(stateChange);
                team.setStatus(Team.Status.LOST);
                change = true;
            }
        }
        if (change) {
            List<Team> winning = new ArrayList<>();
            for (Team team : teams)
                if (team.getStatus() == Team.Status.PLAYING)
                    winning.add(team);
            if (winning.size() == 1) {
                StateChange stateChange = new StateChange(winning.getFirst().getId(), winning.getFirst().getStatus(), Team.Status.WON);
                stateChange.setTurn(turn);
                changes.add(stateChange);
                winning.getFirst().setStatus(Team.Status.WON);
            }
        }
        return change;
    }
}
