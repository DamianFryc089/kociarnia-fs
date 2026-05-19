package damianfryc.chaoschess.server.lobbies.sessions;

import damianfryc.chaoschess.server.utils.BaseSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
public class LobbySessionService extends BaseSessionService<Long> {

    public void addSession(long lobbyId, WebSocketSession session) {
        addSessionFor(lobbyId, session);
    }

    public void removeSession(long lobbyId, WebSocketSession session) {
        removeSessionFor(lobbyId, session);
    }

    public List<WebSocketSession> getSessionsForLobby(long lobbyId) {
        return getSessionsFor(lobbyId);
    }

    public List<Long> getPlayerIdsInLobby(long lobbyId) {
        return getPlayerIdsFor(lobbyId);
    }

    public boolean isPlayerInLobby(long playerId) {
        return isPlayerConnected(playerId);
    }

    public Set<Long> getConnectedPlayerIds() {
        return getConnectedPlayerIdsInternal();
    }

    public void removePlayerFromAllLobbies(long playerId) {
        removePlayerFromAllSessions(playerId);
    }

    public void removeLobbySessions(long lobbyId) {
        removeAllSessionsFor(lobbyId);
    }

    @Override
    protected void logCloseFailure(String contextLabel, IOException e) {
        log.error("Error closing lobby session for {}: {}", contextLabel, e.getMessage());
    }
}
