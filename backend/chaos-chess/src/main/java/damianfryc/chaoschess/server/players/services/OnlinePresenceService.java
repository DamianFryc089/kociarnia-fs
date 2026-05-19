package damianfryc.chaoschess.server.players.services;

import damianfryc.chaoschess.server.games.sessions.GameSessionService;
import damianfryc.chaoschess.server.lobbies.sessions.LobbySessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OnlinePresenceService {
    private static final long REQUEST_IDLE_TIMEOUT_MS = 300 * 1000L;
    private static final long ONLINE_COUNT_REFRESH_MS = 30 * 1000L;

    private final GameSessionService gameSessionService;
    private final LobbySessionService lobbySessionService;
    private volatile long cachedOnlineCount = 0;
    private volatile long lastRequestAt = 0;

    public long getOnlineCount() {
        lastRequestAt = System.currentTimeMillis();
        return cachedOnlineCount;
    }

    @Scheduled(fixedRate = ONLINE_COUNT_REFRESH_MS)
    private void refreshOnlineCount() {
        long now = System.currentTimeMillis();
        if (now - lastRequestAt > REQUEST_IDLE_TIMEOUT_MS) {
            return;
        }
        Set<Long> onlinePlayerIds = new HashSet<>(gameSessionService.getConnectedPlayerIds());
        onlinePlayerIds.addAll(lobbySessionService.getConnectedPlayerIds());
        cachedOnlineCount = onlinePlayerIds.size();
    }
}
