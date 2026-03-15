package damianfryc.chaoschess.server.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;

@Slf4j
public class WsBroadcaster {
    private WsBroadcaster(){}
    public static void toAll(List<WebSocketSession> gameSessions, TextMessage message) {
        for (WebSocketSession session : gameSessions) {
            try {
                if (session.isOpen()) {
                    session.sendMessage(message);
                }
            } catch (IOException | IllegalStateException e) {
                log.warn("Could not send message to session {}: {}", session.getId(), e.getMessage());
            }
        }
    }

    public static void toEnemies(List<WebSocketSession> gameSessions, int senderTeamId, TextMessage message) throws IOException {
        for (WebSocketSession session : gameSessions) {
            List<Integer> teamIds = (List<Integer>) session.getAttributes().get("teamIds");
            if (session.isOpen() && teamIds != null && !teamIds.contains(senderTeamId)) {
                session.sendMessage(message);
            }
        }
    }

    public static void toTeammates(List<WebSocketSession> gameSessions, int targetTeamId, TextMessage message) throws IOException {
        for (WebSocketSession session : gameSessions) {
            List<Integer> teamIds = (List<Integer>) session.getAttributes().get("teamIds");
            if (session.isOpen() && teamIds != null && teamIds.contains(targetTeamId)) {
                session.sendMessage(message);
            }
        }
    }
    public static void toSession(WebSocketSession session, TextMessage message) throws IOException {
        if (session.isOpen()) {
            session.sendMessage(message);
        }
    }
}
