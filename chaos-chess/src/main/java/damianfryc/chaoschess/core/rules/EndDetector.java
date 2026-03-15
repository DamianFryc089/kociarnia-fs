package damianfryc.chaoschess.core.rules;

import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.Team;

import java.util.List;

public interface EndDetector {
    boolean evaluateTeamStatuses(Board board, List<Team> teams);
}
