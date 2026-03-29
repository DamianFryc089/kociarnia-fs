package damianfryc.chaoschess.core.rules;

import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.StateChange;
import damianfryc.chaoschess.core.models.Team;

import java.util.List;

public class OneTeamLeftEndDetector implements EndDetector {
    public boolean evaluateTeamStatuses(Board board, List<Team> teams, List<StateChange> changes, int turn) {
        List<Team> teamLeft = teams.stream().filter(team -> team.getStatus() == Team.Status.PLAYING).toList();
        if (teamLeft.size() == 1) {
            StateChange stateChange = new StateChange(teamLeft.getFirst().getId(), teamLeft.getFirst().getStatus(), Team.Status.WON);
            stateChange.setTurn(turn);
            changes.add(stateChange);
            teamLeft.getFirst().setStatus(Team.Status.WON);
            return true;
        }
        return false;
    }
}
