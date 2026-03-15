package damianfryc.chaoschess.server.games.dto;

import java.util.List;

public record CreateGameRequest(
        List<List<Long>> teams,
        int gameTypeId
) {

}
