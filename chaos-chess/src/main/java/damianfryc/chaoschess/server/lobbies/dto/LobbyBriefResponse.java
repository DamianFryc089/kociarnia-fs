package damianfryc.chaoschess.server.lobbies.dto;

public record LobbyBriefResponse(
        int lobbyId,
        boolean isPrivate,
        int size,
        long ownerId) {

}
