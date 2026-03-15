package damianfryc.chaoschess.server.lobbies.mappers;

import damianfryc.chaoschess.server.chats.ChatMessageOut;
import damianfryc.chaoschess.server.lobbies.dto.CreateGameResponse;
import damianfryc.chaoschess.server.lobbies.dto.LobbyResponse;
import damianfryc.chaoschess.server.utils.WsMessage;
import org.springframework.web.socket.TextMessage;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;


public class WsLobbyMessageMapper {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private WsLobbyMessageMapper() {
    }

    public static TextMessage toWsTextMessage(Object object) {
        return new TextMessage(toJsonMessage(object));
    }

    public static String toJsonMessage(Object object) {
        WsMessage<?> msg;

        switch (object) {
            case LobbyResponse lobbyResponse -> msg = new WsMessage<>("LOBBY_STATE", lobbyResponse);
            case ChatMessageOut chatMessageOut -> msg = new WsMessage<>("CHAT_MESSAGE", chatMessageOut);
            case CreateGameResponse createGameResponse -> msg = new WsMessage<>("GAME_CREATED", createGameResponse);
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
            throw new RuntimeException("Cannot parse message. Invalid format");
        }
    }

}