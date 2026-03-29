package damianfryc.chaoschess.server.lobbies.dto;

import java.util.List;
import java.util.Set;

public record LobbyResponse(
            int lobbyId,
            long ownerId,
            int boardId,
            int boardSeed,
            List<List<Long>> teams,
            boolean isPrivate,
            boolean isOpen,
            String name,
            Set<Long> playersInLobby
) {

}
