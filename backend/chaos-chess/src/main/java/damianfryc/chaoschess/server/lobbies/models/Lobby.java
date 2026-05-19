package damianfryc.chaoschess.server.lobbies.models;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Builder
@Data
public class Lobby {
    private int lobbyId;
    private String name;
    private long ownerId;
    private boolean isPrivate;
    private boolean isOpen;
    private Set<Long> playersInLobby;
    private List<List<Long>> teams;
    private int boardId;

    @Builder.Default
    private int boardSeed = 0;

    @Builder.Default
    private long teamTimeMillis = -1L;
}
