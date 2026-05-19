package damianfryc.chaoschess.server.lobbies.sessions;

import damianfryc.chaoschess.server.chats.ChatMessageIn;
import damianfryc.chaoschess.server.chats.ChatMessageOut;
import damianfryc.chaoschess.server.games.mappers.WsGameMessageMapper;
import damianfryc.chaoschess.server.games.services.GameService;
import damianfryc.chaoschess.server.games.sessions.GameSessionService;
import damianfryc.chaoschess.server.lobbies.dto.CreateGameResponse;
import damianfryc.chaoschess.server.lobbies.dto.LobbyChangeRequest;
import damianfryc.chaoschess.server.lobbies.dto.LobbyResponse;
import damianfryc.chaoschess.server.lobbies.mappers.WsLobbyMessageMapper;
import damianfryc.chaoschess.server.lobbies.services.LobbyService;
import damianfryc.chaoschess.server.utils.WsBroadcaster;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@AllArgsConstructor
public class LobbyMessageHandler {

    private final LobbyService lobbyService;
    private final GameService gameService;
    private final GameSessionService gameSessionService;
    private final LobbySessionService lobbySessionService;


    public void sendLobbyState(WsLobbyUserSession ctx, boolean toAll) throws IOException {
        if (toAll) sendLobbyStateAll(ctx.lobbyId());
        else sendLobbyState(ctx.session(), ctx.lobbyId());
    }

    public void sendLobbyState(WebSocketSession session, int lobbyId) throws IOException {
        LobbyResponse lobbyInfo = lobbyService.getLobbyInfo(lobbyId);
        TextMessage lobbyStateMessage = WsLobbyMessageMapper.toWsTextMessage(lobbyInfo);
        WsBroadcaster.toSession(session, lobbyStateMessage);
    }

    public void sendLobbyStateAll(int lobbyId) {
        LobbyResponse lobbyInfo = lobbyService.getLobbyInfo(lobbyId);
        TextMessage lobbyStateMessage = WsLobbyMessageMapper.toWsTextMessage(lobbyInfo);

        WsBroadcaster.toAll(lobbySessionService.getSessionsForLobby(lobbyId), lobbyStateMessage);
    }

    public void handleChatMessage(WsLobbyUserSession ctx, ChatMessageIn chatMessageIn) {
        List<WebSocketSession> theLobbySessions = lobbySessionService.getSessionsForLobby(ctx.lobbyId());

        ChatMessageOut chatMessageOut = new ChatMessageOut(
                ctx.playerId().orElseThrow(),
                "GLOBAL",
                chatMessageIn.message()
        );
        TextMessage chatMessageMessage = WsGameMessageMapper.toWsTextMessage(chatMessageOut);

        WsBroadcaster.toAll(theLobbySessions, chatMessageMessage);
    }

    public void handleLobbyChange(WsLobbyUserSession ctx, LobbyChangeRequest lobbyChangeRequest) throws Exception {
        lobbyService.updateLobby(ctx.lobbyId(), ctx.playerId().orElseThrow(), lobbyChangeRequest);

        // send lobby state to all users in the lobby
        LobbyResponse lobbyInfo = lobbyService.getLobbyInfo(ctx.lobbyId());
        TextMessage lobbyStateMessage = WsLobbyMessageMapper.toWsTextMessage(lobbyInfo);
        WsBroadcaster.toAll(lobbySessionService.getSessionsForLobby(ctx.lobbyId()), lobbyStateMessage);

    }

    public WsLobbyUserSession registerSession(WebSocketSession session, int lobbyId) throws IOException {
        WsLobbyUserSession playerContext = new WsLobbyUserSession(session, lobbyId);


        if (!lobbyService.lobbyExists(lobbyId)) {
            log.warn("Lobby with id {} does not exist, closing session", lobbyId);
            session.close(new CloseStatus(CloseStatus.POLICY_VIOLATION.getCode(), "LOBBY_NOT_FOUND"));
            return null;
        }

        if (playerContext.playerId().isPresent()) {
            long playerId = playerContext.playerId().get();

            gameSessionService.removePlayerFromAllGames(playerId);
            lobbySessionService.removePlayerFromAllLobbies(playerId);

            playerContext.setLobbyId(lobbyId);
            lobbyService.addPlayerToLobby(lobbyId, playerContext.playerId().orElseThrow());
        }
        lobbySessionService.addSession(lobbyId, session);
        return playerContext;
    }

    public void createGame(WsLobbyUserSession ctx) throws IllegalAccessException {
        Long playerId = ctx.playerId().orElseThrow();
        if (!lobbyService.isHost(playerId, ctx.lobbyId())) {
            throw new IllegalAccessException("Only the host can create the game");
        }
        try {
            LobbyResponse lobbyInfo = lobbyService.getLobbyInfo(ctx.lobbyId());

            String suffix = "'s Lobby";
            String lobbyName = lobbyInfo.name();
            String gameName = lobbyName.endsWith(suffix)
                    ? lobbyName.substring(0, lobbyName.length() - suffix.length()) + "'s Game"
                    : lobbyName;

            CreateGameResponse createGameResponse = gameService.createGame(
                    lobbyInfo.boardId(),
                    lobbyInfo.boardSeed(),
                    lobbyInfo.teams(),
                    lobbyInfo.teamTimeMillis(),
                    gameName
            );

            TextMessage lobbyCreatedMessage = WsLobbyMessageMapper.toWsTextMessage(createGameResponse);
            WsBroadcaster.toAll(lobbySessionService.getSessionsForLobby(ctx.lobbyId()), lobbyCreatedMessage);


            for (WebSocketSession session : lobbySessionService.getSessionsForLobby(ctx.lobbyId())) {
                if (session.isOpen()) {
                    session.close(CloseStatus.NORMAL);
                }
            }

            lobbyService.removeLobby(lobbyInfo.lobbyId());
            lobbySessionService.removeLobbySessions(ctx.lobbyId());


        } catch (Exception e) {
            try {
                WsBroadcaster.toSession(ctx.session(), WsLobbyMessageMapper.errorMessage(e.getMessage()));
            } catch (IOException ignored) {
                // ignored
            }
        }
    }

    public void unregisterSession(WebSocketSession session) {
        Object lobbyIdObj = session.getAttributes().get("lobbyId");
        if (lobbyIdObj == null) return;

        int lobbyId = (Integer) lobbyIdObj;

        long playerId = (Long) session.getAttributes().get("playerId");
        try {
            lobbyService.removePlayerFromLobby(lobbyId, playerId);
            lobbySessionService.removeSession(lobbyId, session);
            sendLobbyStateAll(lobbyId);
        } catch (IllegalArgumentException e) {
            // lobby might have been deleted, ignore
        }
    }

}
