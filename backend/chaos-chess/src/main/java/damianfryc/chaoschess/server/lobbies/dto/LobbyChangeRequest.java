package damianfryc.chaoschess.server.lobbies.dto;

import java.util.List;

public record LobbyChangeRequest(
            boolean isPrivate,
            String name,
            List<List<Long>> teams,
            int boardId,
            int boardSeed,
            long ownerId,
            long teamTimeMillis,
            boolean isOpen
) {

}
