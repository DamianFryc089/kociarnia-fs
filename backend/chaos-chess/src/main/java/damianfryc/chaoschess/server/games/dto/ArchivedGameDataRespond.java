package damianfryc.chaoschess.server.games.dto;

import damianfryc.chaoschess.core.models.TurnOrderEntry;

import java.time.Instant;
import java.util.List;

public record ArchivedGameDataRespond(
        Long gameId,
        String gameName,
        Integer boardId,
        Integer boardSeed,
        Instant startedAt,
        Instant finishedAt,
        List<TeamInfo> teams,
        List<TurnOrderEntry> turnOrder
) {
}
