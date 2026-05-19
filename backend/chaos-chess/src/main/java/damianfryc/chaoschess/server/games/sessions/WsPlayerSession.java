package damianfryc.chaoschess.server.games.sessions;

import org.springframework.web.socket.WebSocketSession;

import java.util.List;
import java.util.Optional;

public class WsPlayerSession {
    private final WebSocketSession session;
    private final long gameId;

    public WsPlayerSession(WebSocketSession session, long gameId) {
        this.session = session;
        this.gameId = gameId;
        setGameId(gameId);
    }

    public WsPlayerSession(WebSocketSession session) {
        this.session = session;
        Object gid = session.getAttributes().get("gameId");
        if (gid == null) {
            throw new IllegalStateException("Game ID missing");
        }
        this.gameId = (Long) gid;
    }

    public WebSocketSession session() {
        return session;
    }

    public Optional<Long> playerId() {
        return Optional.ofNullable((Long) session.getAttributes().get("playerId"));
    }

    public Optional<List<Integer>> teamIds() {
        Object value = session.getAttributes().get("teamIds");
        if (value instanceof List<?> list) {
            return Optional.of((List<Integer>) list);
        }
        return Optional.empty();
    }

    public long gameId() {
        return gameId;
    }

    public void setTeamIds(List<Integer> teamIds) {
        session.getAttributes().put("teamIds", teamIds);
    }

    public void setPlayerId(long playerId) {
        session.getAttributes().put("playerId", playerId);
    }
    public void setGameId(long gameId) {
        session.getAttributes().put("gameId", gameId);
    }

    public boolean isSpectator() {
        return playerId().isEmpty() || teamIds().isEmpty();
    }
}