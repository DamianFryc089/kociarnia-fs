package damianfryc.chaoschess.server.games.dto;


import damianfryc.chaoschess.core.models.Team;

import java.util.List;

public record TeamInfo(
        Team.Status status,
        int teamId,
        List<Long> players,
        long time
) {
}
