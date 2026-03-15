package damianfryc.chaoschess.server;

import damianfryc.chaoschess.server.games.sessions.GameWebSocketHandler;
import damianfryc.chaoschess.server.lobbies.sessions.LobbyWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import java.util.Arrays;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final GameWebSocketHandler moveHandler;
    private final LobbyWebSocketHandler lobbyHandler;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        String[] origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .toArray(String[]::new);

        registry.addHandler(moveHandler, "/ws/games/{gameId}")
                .setAllowedOrigins(origins);
        registry.addHandler(lobbyHandler, "/ws/lobbies/{gameId}")
                .setAllowedOrigins(origins);
    }

}
