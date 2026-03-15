package damianfryc.chaoschess.server.lobbies.sessions;

import org.springframework.web.socket.WebSocketSession;

import java.util.Optional;

public class WsLobbyUserSession {
    private final WebSocketSession session;
    private final int lobbyId;

    public WsLobbyUserSession(WebSocketSession session, int lobbyId) {
        this.session = session;
        this.lobbyId = lobbyId;
        setLobbyId(lobbyId);
    }

    public WsLobbyUserSession(WebSocketSession session) {
        this.session = session;
        Object gid = session.getAttributes().get("lobbyId");
        if (gid == null) {
            throw new IllegalStateException("Game ID missing");
        }
        this.lobbyId = (Integer) gid;
    }

    public WebSocketSession session() {
        return session;
    }

    public Optional<Long> playerId() {
        return Optional.ofNullable((Long) session.getAttributes().get("playerId"));
    }

    public int lobbyId() {
        return lobbyId;
    }

    public void setPlayerId(long playerId) {
        session.getAttributes().put("playerId", playerId);
    }
    public void setLobbyId(int lobbyId) {
        session.getAttributes().put("lobbyId", lobbyId);
    }

}