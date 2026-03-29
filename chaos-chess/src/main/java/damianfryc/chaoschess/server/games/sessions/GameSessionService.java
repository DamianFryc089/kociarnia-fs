package damianfryc.chaoschess.server.games.sessions;

import damianfryc.chaoschess.server.utils.BaseSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
public class GameSessionService extends BaseSessionService<Long> {

    public void addSession(long gameId, WebSocketSession session) {
        addSessionFor(gameId, session);
    }

    public void removeSession(long gameId, WebSocketSession session) {
        removeSessionFor(gameId, session);
    }

    public List<WebSocketSession> getSessionsForGame(long gameId) {
        return getSessionsFor(gameId);
    }

    public boolean isPlayerInGame(long playerId) {
        return isPlayerConnected(playerId);
    }

    public Set<Long> getConnectedPlayerIds() {
        return getConnectedPlayerIdsInternal();
    }

    public void removePlayerFromAllGames(long playerId) {
        removePlayerFromAllSessions(playerId);
    }

    public void removeGameSessions(long gameId) {
        removeAllSessionsFor(gameId);
    }

    @Override
    protected void logCloseFailure(String contextLabel, IOException e) {
        log.error("Error closing game session for {}: {}", contextLabel, e.getMessage());
    }
}
