package damianfryc.chaoschess.server.lobbies.sessions;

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
public class LobbySessionService {
    private final Map<Integer, List<WebSocketSession>> lobbySessions = new ConcurrentHashMap<>();

    public void addSession(int lobbyId, WebSocketSession session) {
        lobbySessions.computeIfAbsent(lobbyId, k -> new CopyOnWriteArrayList<>()).add(session);
    }

    // Remove a session from lobby; remove lobby entry when it becomes empty.
    public void removeSession(int lobbyId, WebSocketSession session) {
        List<WebSocketSession> sessions = lobbySessions.get(lobbyId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) lobbySessions.remove(lobbyId);
        }
    }

    public List<WebSocketSession> getSessionsForLobby(int lobbyId) {
        return lobbySessions.getOrDefault(lobbyId, List.of());
    }

    public List<Long> getPlayerIdsInLobby(int lobbyId) {
        return lobbySessions.getOrDefault(lobbyId, List.of()).stream()
                .map(session -> session.getAttributes().get("playerId"))
                .filter(Long.class::isInstance)
                .map(Long.class::cast)
                .toList();
    }

    public boolean isPlayerInLobby(long playerId) {
        return lobbySessions.values().stream()
                .flatMap(List::stream)
                .anyMatch(session -> isSamePlayer(session, playerId));
    }

    private boolean isSamePlayer(WebSocketSession session, long playerId) {
        Object attr = session.getAttributes().get("playerId");
        return attr instanceof Long && (Long) attr == playerId;
    }

    public void removePlayerFromAllLobbies(long playerId) {
        List<WebSocketSession> sessionsToClose = new ArrayList<>();

        lobbySessions.forEach((lobbyId, sessions) -> sessions.removeIf(session -> {
            Object attrId = session.getAttributes().get("playerId");
            if (Long.valueOf(playerId).equals(attrId)) {
                sessionsToClose.add(session);
                return true;
            }
            return false;
        }));

        for (WebSocketSession session : sessionsToClose) {
            try {
                if (session.isOpen()) {
                    session.close(CloseStatus.SESSION_NOT_RELIABLE);
                }
            } catch (IOException e) {
                log.error("Error closing lobby session for player {}: {}", playerId, e.getMessage());
            }
        }
    }

    public void removeLobbySessions(int lobbyId) {
        List<WebSocketSession> sessions = lobbySessions.remove(lobbyId);
        if (sessions != null) {
            sessions.forEach(session -> {
                try {
                    if (session.isOpen()) {
                        session.close(CloseStatus.SESSION_NOT_RELIABLE);
                    }
                } catch (IOException e) {
                    log.error("Error closing session for lobby {}: {}", lobbyId, e.getMessage());
                }
            });
        }
    }
}