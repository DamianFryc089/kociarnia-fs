package damianfryc.chaoschess.server.games.sessions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Component
public class GameSessionService {
    private final Map<Long, List<WebSocketSession>> gameSessions = new ConcurrentHashMap<>();

    public void addSession(long gameId, WebSocketSession session) {
        gameSessions.computeIfAbsent(gameId, k -> new CopyOnWriteArrayList<>()).add(session);
    }

    public void removeSession(long gameId, WebSocketSession session) {
        List<WebSocketSession> sessions = gameSessions.get(gameId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) gameSessions.remove(gameId);
        }
    }

    public List<WebSocketSession> getSessionsForGame(long gameId) {
        return gameSessions.getOrDefault(gameId, List.of());
    }

    public boolean isPlayerInGame(long playerId) {
        return gameSessions.values().stream()
                .flatMap(List::stream)
                .anyMatch(session -> isSamePlayer(session, playerId));
    }

    private boolean isSamePlayer(WebSocketSession session, long playerId) {
        Object attr = session.getAttributes().get("playerId");
        return attr instanceof Long && (Long) attr == playerId;
    }

    public void removePlayerFromAllGames(long playerId) {
        List<WebSocketSession> sessionsToClose = new ArrayList<>();

        gameSessions.forEach((gameId, sessions) -> {
            sessions.removeIf(session -> {
                Object attrId = session.getAttributes().get("playerId");
                if (Long.valueOf(playerId).equals(attrId)) {
                    sessionsToClose.add(session);
                    return true;
                }
                return false;
            });
        });

        for (WebSocketSession session : sessionsToClose) {
            try {
                if (session.isOpen()) {
                    session.close(CloseStatus.SESSION_NOT_RELIABLE);
                }
            } catch (IOException e) {
                log.error("Error closing session for player {}: {}", playerId, e.getMessage());
            }
        }
    }

    public void removeGameSessions(long gameId) {
        List<WebSocketSession> sessions = gameSessions.remove(gameId);
        if (sessions != null) {
            sessions.forEach(session -> {
                try {
                    if (session.isOpen()) {
                        session.close(CloseStatus.SESSION_NOT_RELIABLE);
                    }
                } catch (IOException e) {
                    log.error("Error closing session for game {}: {}", gameId, e.getMessage());
                }
            });
        }
    }
}