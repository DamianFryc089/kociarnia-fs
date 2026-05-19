package damianfryc.chaoschess.server.lobbies.sessions;

import damianfryc.chaoschess.server.chats.ChatMessageIn;
import damianfryc.chaoschess.server.lobbies.dto.LobbyChangeRequest;
import damianfryc.chaoschess.server.lobbies.mappers.WsLobbyMessageMapper;
import damianfryc.chaoschess.server.utils.SessionExtractor;
import damianfryc.chaoschess.server.utils.WsBroadcaster;
import damianfryc.chaoschess.server.utils.WsMessage;
import damianfryc.core.jwt.JwtService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

import java.io.IOException;

@Slf4j
@Component
@AllArgsConstructor
public class LobbyWebSocketHandler extends TextWebSocketHandler {
    private final LobbyMessageHandler lobbyMessageHandler;
    private final JwtService jwtService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        String query = session.getUri() != null ? session.getUri().getQuery() : null;
        String token = SessionExtractor.extractTokenFromQuery(query);

        if (token != null && jwtService.isTokenValid(token)) {
            Long playerId = jwtService.extractUserId(token);
            session.getAttributes().put("playerId", playerId);
        } else {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        int lobbyId = SessionExtractor.getIdFromSession(session);
        WsLobbyUserSession playerContext = lobbyMessageHandler.registerSession(session, lobbyId);
        if (playerContext != null) {
            lobbyMessageHandler.sendLobbyState(playerContext, true);
        }
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            WsMessage<JsonNode> payloadMessage = WsLobbyMessageMapper.parse(message.getPayload());
            WsLobbyUserSession playerContext = new WsLobbyUserSession(session);

            switch (payloadMessage.type()) {
                case "LOBBY_CHANGE" -> lobbyMessageHandler.handleLobbyChange(playerContext,
                        WsLobbyMessageMapper.parsePayload(payloadMessage.payload(), LobbyChangeRequest.class)
                );
                case "CHAT_MESSAGE" -> lobbyMessageHandler.handleChatMessage(playerContext,
                        WsLobbyMessageMapper.parsePayload(payloadMessage.payload(), ChatMessageIn.class)
                );
                case "PING" -> WsBroadcaster.toSession(playerContext.session(), new TextMessage("{\"type\":\"PONG\"}"));
                case "CREATE_GAME" -> lobbyMessageHandler.createGame(playerContext);
                case "LOBBY_STATE" -> lobbyMessageHandler.sendLobbyState(playerContext, false);
                default -> WsBroadcaster.toSession(playerContext.session(),
                        WsLobbyMessageMapper.errorMessage("Unknown message type")
                );
            }
        } catch (JacksonException e) {
            try {
                session.close(CloseStatus.BAD_DATA);
            } catch (IOException ignored) {
            }
        } catch (Exception e) {
            try {
                WsBroadcaster.toSession(session, WsLobbyMessageMapper.errorMessage(e.getMessage()));
            } catch (IOException ignored) {
            }
        }
    }


    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.warn("Lobby websocket transport error for session {}: {}", session.getId(), exception.getMessage(), exception);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        log.info("Lobby websocket closed for session {} with code {} and reason {}",
                session.getId(), status.getCode(), status.getReason());
        lobbyMessageHandler.unregisterSession(session);
    }
}
