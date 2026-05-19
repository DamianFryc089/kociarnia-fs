package damianfryc.chaoschess.server.lobbies.dto;

public record CreateLobbyResponse(
        boolean success,
        int lobbyId
) {
}
