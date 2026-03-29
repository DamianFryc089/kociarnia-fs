package damianfryc.chaoschess.server.games.dto;

import damianfryc.chaoschess.core.models.TurnOrderEntry;

import java.util.List;

public record GameInfo(
        String gameName,
        List<TeamInfo> teams,
        List<TurnOrderEntry> turnOrder,
        Integer boardId,
        Integer boardSeed
) {
}
