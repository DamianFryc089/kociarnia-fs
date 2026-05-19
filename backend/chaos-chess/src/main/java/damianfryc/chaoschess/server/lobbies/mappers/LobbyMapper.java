package damianfryc.chaoschess.server.lobbies.mappers;

import damianfryc.chaoschess.server.lobbies.dto.LobbyBriefResponse;
import damianfryc.chaoschess.server.lobbies.dto.LobbyResponse;
import damianfryc.chaoschess.server.lobbies.models.Lobby;

public class LobbyMapper {
    private LobbyMapper() {}

    public static LobbyBriefResponse toDtoBrief(Lobby lobby) {
        return new LobbyBriefResponse(
                lobby.getLobbyId(),
                lobby.isPrivate(),
                lobby.getPlayersInLobby().size(),
                lobby.getOwnerId()
        );
    }
    public static LobbyResponse toDtoDetailed(Lobby lobby) {
        return new LobbyResponse(
                lobby.getLobbyId(),
                lobby.getOwnerId(),
                lobby.getBoardId(),
                lobby.getBoardSeed(),
                lobby.getTeamTimeMillis(),
                lobby.getTeams(),
                lobby.isPrivate(),
                lobby.isOpen(),
                lobby.getName(),
                lobby.getPlayersInLobby()
        );
    }
}
