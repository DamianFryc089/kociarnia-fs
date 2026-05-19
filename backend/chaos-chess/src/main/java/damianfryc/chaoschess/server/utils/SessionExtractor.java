package damianfryc.chaoschess.server.utils;

import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;

public class SessionExtractor {

    private SessionExtractor(){}
    public static int getIdFromSession(WebSocketSession session) throws RuntimeException, IOException {
        String path = Objects.requireNonNull(session.getUri()).getPath();
        String gameIdStr = path.substring(path.lastIndexOf('/') + 1);

        try {
            return Integer.parseInt(gameIdStr);
        } catch (NumberFormatException e) {
            session.close(CloseStatus.BAD_DATA);
            return -1;
        }
    }


    public static String extractTokenFromQuery(String query) {
        if (query == null) return null;
        return Arrays.stream(query.split("&"))
                .filter(param -> param.startsWith("accessToken="))
                .map(param -> param.substring("accessToken=".length()))
                .findFirst()
                .orElse(null);
    }
}
