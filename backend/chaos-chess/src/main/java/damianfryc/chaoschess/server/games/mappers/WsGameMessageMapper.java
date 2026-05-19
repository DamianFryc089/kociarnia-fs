package damianfryc.chaoschess.server.games.mappers;

import damianfryc.chaoschess.core.models.ActionResult;
import damianfryc.chaoschess.server.chats.ChatMessageOut;
import damianfryc.chaoschess.server.games.dto.GameInfo;
import damianfryc.chaoschess.server.games.dto.GameOutcome;
import damianfryc.chaoschess.server.games.dto.GameStateValue;
import damianfryc.chaoschess.server.games.dto.OfferResponse;
import damianfryc.chaoschess.server.utils.WsMessage;
import org.springframework.web.socket.TextMessage;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;


public class WsGameMessageMapper {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private WsGameMessageMapper() {
    }

    public static TextMessage toWsTextMessage(Object object) {
        return new TextMessage(toJsonMessage(object));
    }

    public static String toJsonMessage(Object object) {
        WsMessage<?> msg;

        switch (object) {
            case GameStateValue gameStateValue -> msg = new WsMessage<>("GAME_STATE", gameStateValue);
            case GameInfo gameInfo -> msg = new WsMessage<>("GAME_INFO", gameInfo);
            case ChatMessageOut chatMessageOut -> msg = new WsMessage<>("CHAT_MESSAGE", chatMessageOut);
            case ActionResult actionResult -> msg = new WsMessage<>("ACTION_RESPONSE", actionResult);
            case GameOutcome gameOutcome -> msg = new WsMessage<>("GAME_OUTCOME", gameOutcome);
            case OfferResponse offerResponse -> msg = new WsMessage<>("OFFER_RESPONSE", offerResponse);
            default -> throw new IllegalArgumentException("Cannot map class: " + object.getClass().getSimpleName());
        }

        return objectMapper.writeValueAsString(msg);
    }

    public static TextMessage errorMessage(String errorText) {
        return new TextMessage(
                objectMapper.writeValueAsString(new WsMessage<>("ERROR", errorText))
        );
    }

    public static <T> T parsePayload(JsonNode payload, Class<T> clazz) {
        try {
            return objectMapper.treeToValue(payload, clazz);
        } catch (Exception e) {
            throw new RuntimeException("Cannot parse payload to " + clazz.getSimpleName(), e);
        }
    }

    public static WsMessage<JsonNode> parse(String json) {
        try {
            return objectMapper.readValue(
                    json,
                    objectMapper.getTypeFactory().constructParametricType(WsMessage.class, JsonNode.class)
            );
        } catch (Exception e) {
            throw new RuntimeException("Cannot parse WsMessage: " + json, e);
        }
    }

}