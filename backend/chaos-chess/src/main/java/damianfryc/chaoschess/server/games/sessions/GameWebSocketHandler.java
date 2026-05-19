package damianfryc.chaoschess.server.games.sessions;

import damianfryc.chaoschess.core.models.OfferRequest;
import damianfryc.chaoschess.server.chats.ChatMessageIn;
import damianfryc.chaoschess.server.games.dto.ActionRequest;
import damianfryc.chaoschess.server.games.mappers.WsGameMessageMapper;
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
public class GameWebSocketHandler extends TextWebSocketHandler {
    private final GameMessageHandler gameMessageHandler;
    private final JwtService jwtService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        String query = session.getUri() != null ? session.getUri().getQuery() : null;
        String token = SessionExtractor.extractTokenFromQuery(query);

        if (token != null) {
            if (jwtService.isTokenValid(token)) {
                Long playerId = jwtService.extractUserId(token);
                session.getAttributes().put("playerId", playerId);
            }
            else {
                log.warn("Invalid JWT token in WebSocket connection: {}", token);
//                session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Invalid token"));
//                return;
            }
        }

        int gameId = SessionExtractor.getIdFromSession(session);
        WsPlayerSession playerContext = gameMessageHandler.registerSession(session, gameId);
        if (playerContext != null) {
            gameMessageHandler.sendGameInfo(playerContext);
            gameMessageHandler.sendGameState(playerContext);
        }
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            WsMessage<JsonNode> payloadMessage = WsGameMessageMapper.parse(message.getPayload());
            WsPlayerSession playerContext = new WsPlayerSession(session);

            switch (payloadMessage.type()) {
                case "ACTION" -> gameMessageHandler.handleAction(playerContext,
                        WsGameMessageMapper.parsePayload(payloadMessage.payload(), ActionRequest.class)
                );
                case "CHAT_MESSAGE" -> gameMessageHandler.handleChatMessage(playerContext,
                        WsGameMessageMapper.parsePayload(payloadMessage.payload(), ChatMessageIn.class)
                );
                case "PING" -> WsBroadcaster.toSession(playerContext.session(), new TextMessage("{\"type\":\"PONG\"}"));
                case "REQUEST_GAME_STATE" -> gameMessageHandler.sendGameState(playerContext);
                case "REQUEST_GAME_INFO" -> gameMessageHandler.sendGameInfo(playerContext);
                case "OFFER_REQUEST" -> gameMessageHandler.handleOffer(playerContext,
                        WsGameMessageMapper.parsePayload(payloadMessage.payload(), OfferRequest.class));
                default -> WsBroadcaster.toSession(playerContext.session(),
                        WsGameMessageMapper.errorMessage("Unknown message type")
                );
            }
        } catch (JacksonException | IllegalStateException e) {
            try {
                session.close(CloseStatus.BAD_DATA);
            } catch (IOException ignored) {
                // ignored
            }
        } catch (Exception e) {
            try {
                log.error("WebSocket handler failed", e);
                WsBroadcaster.toSession(session, WsGameMessageMapper.errorMessage(e.getMessage()));
            } catch (IOException ignored) {
                // ignored
            }
        }
    }


    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.warn("Game websocket transport error for session {}: {}", session.getId(), exception.getMessage(), exception);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        log.info("Game websocket closed for session {} with code {} and reason {}",
                session.getId(), status.getCode(), status.getReason());
        gameMessageHandler.unregisterSession(session);
    }
}
