package damianfryc.chaoschess.server.utils;

import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public abstract class BaseSessionService<K> {
    private final Map<K, List<WebSocketSession>> sessionsByKey = new ConcurrentHashMap<>();

    protected void addSessionFor(K key, WebSocketSession session) {
        sessionsByKey.computeIfAbsent(key, k -> new CopyOnWriteArrayList<>()).add(session);
    }

    protected void removeSessionFor(K key, WebSocketSession session) {
        List<WebSocketSession> sessions = sessionsByKey.get(key);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                sessionsByKey.remove(key);
            }
        }
    }

    protected List<WebSocketSession> getSessionsFor(K key) {
        return sessionsByKey.getOrDefault(key, List.of());
    }

    protected boolean isPlayerConnected(long playerId) {
        return sessionsByKey.values().stream()
                .flatMap(List::stream)
                .anyMatch(session -> hasPlayerId(session, playerId));
    }

    protected Set<Long> getConnectedPlayerIdsInternal() {
        return sessionsByKey.values().stream()
                .flatMap(List::stream)
                .filter(WebSocketSession::isOpen)
                .map(session -> session.getAttributes().get("playerId"))
                .filter(Long.class::isInstance)
                .map(Long.class::cast)
                .collect(Collectors.toSet());
    }

    protected List<Long> getPlayerIdsFor(K key) {
        return getSessionsFor(key).stream()
                .map(session -> session.getAttributes().get("playerId"))
                .filter(Long.class::isInstance)
                .map(Long.class::cast)
                .toList();
    }

    protected void removePlayerFromAllSessions(long playerId) {
        List<WebSocketSession> sessionsToClose = new ArrayList<>();

        sessionsByKey.forEach((key, sessions) ->
                sessions.removeIf(session -> {
            if (hasPlayerId(session, playerId)) {
                sessionsToClose.add(session);
                return true;
            }
            return false;
        }));

        closeSessions(sessionsToClose, "player " + playerId);
    }

    protected void removeAllSessionsFor(K key) {
        List<WebSocketSession> sessions = sessionsByKey.remove(key);
        if (sessions != null) {
            closeSessions(sessions, String.valueOf(key));
        }
    }

    private boolean hasPlayerId(WebSocketSession session, long playerId) {
        Object attr = session.getAttributes().get("playerId");
        return attr instanceof Long && (Long) attr == playerId;
    }

    private void closeSessions(List<WebSocketSession> sessions, String contextLabel) {
        for (WebSocketSession session : sessions) {
            try {
                if (session.isOpen()) {
                    session.close(CloseStatus.SESSION_NOT_RELIABLE);
                }
            } catch (IOException e) {
                logCloseFailure(contextLabel, e);
            }
        }
    }

    protected abstract void logCloseFailure(String contextLabel, IOException e);
}
