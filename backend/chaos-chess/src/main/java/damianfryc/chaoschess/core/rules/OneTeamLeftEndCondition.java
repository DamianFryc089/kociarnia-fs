package damianfryc.chaoschess.core.rules;

import damianfryc.chaoschess.core.GameContext;
import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.Team;

import java.util.List;

public class OneTeamLeftEndCondition extends EndCondition {
    public OneTeamLeftEndCondition(GameContext context) {
        super(context);
    }

    public boolean evaluate(Board board) {
        List<Team> teamLeft = ctx.getTeams()
                .stream()
                .filter(team -> team.getStatus() == Team.Status.PLAYING)
                .toList();

        if (teamLeft.size() == 1) {
            ctx.applyTeamStatusChange(teamLeft.getFirst().getId(), Team.Status.WON);
            return true;
        }
        return false;
    }
}
