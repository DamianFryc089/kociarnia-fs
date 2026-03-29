package damianfryc.chaoschess.server.games.sessions;

import damianfryc.chaoschess.core.models.ActionResult;
import damianfryc.chaoschess.core.models.Game;
import damianfryc.chaoschess.core.models.OfferRequest;
import damianfryc.chaoschess.core.models.OfferResult;
import damianfryc.chaoschess.server.chats.ChatMessageIn;
import damianfryc.chaoschess.server.chats.ChatMessageOut;
import damianfryc.chaoschess.server.games.dto.*;
import damianfryc.chaoschess.server.games.mappers.WsGameMessageMapper;
import damianfryc.chaoschess.server.games.services.GameService;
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
public class GameMessageHandler {

    private final GameService gameService;
    private final GameSessionService gameSessionService;

    public void sendGameInfo(WsPlayerSession ctx) throws IOException {
        GameInfo gameInfo = gameService.getGameInfo(ctx.gameId());
        TextMessage gameStateMessage = WsGameMessageMapper.toWsTextMessage(gameInfo);
        WsBroadcaster.toSession(ctx.session(), gameStateMessage);
    }

    public void sendGameState(WsPlayerSession ctx) throws IOException {
        GameStateValue gameStateValue = gameService.getGameState(ctx.gameId());
        TextMessage gameStateMessage = WsGameMessageMapper.toWsTextMessage(gameStateValue);
        WsBroadcaster.toSession(ctx.session(), gameStateMessage);
    }

    public void handleChatMessage(WsPlayerSession ctx, ChatMessageIn chatMessageIn) throws Exception {

        if (ctx.teamIds().isEmpty()) {
            WsBroadcaster.toSession(ctx.session(), WsGameMessageMapper.errorMessage("You must be a player to send chat messages!"));
            return;
        }

        List<Integer> senderTeamIds = ctx.teamIds().get();

        List<WebSocketSession> theGameSessions = gameSessionService.getSessionsForGame(ctx.gameId());
        ChatMessageOut chatMessageOut = new ChatMessageOut(
                ctx.playerId().orElseThrow(),
                chatMessageIn.type(),
                chatMessageIn.message()
        );
        TextMessage chatMessageMessage = WsGameMessageMapper.toWsTextMessage(chatMessageOut);
        switch (chatMessageIn.type()) {
            case "GLOBAL" -> WsBroadcaster.toAll(theGameSessions, chatMessageMessage);
            case "TEAM" ->
                    WsBroadcaster.toTeammates(theGameSessions, senderTeamIds.getFirst(), chatMessageMessage);
            case "ENEMY" -> WsBroadcaster.toEnemies(theGameSessions, senderTeamIds.getFirst(), chatMessageMessage);
            default -> throw new IllegalArgumentException("Unknown chat message type: " + chatMessageIn.type());
        }
    }

    public void handleAction(WsPlayerSession ctx, ActionRequest actionRequest) throws Exception {

        if (ctx.isSpectator()) {
            WsBroadcaster.toSession(ctx.session(), WsGameMessageMapper.errorMessage("Spectators cannot move pieces!"));
            return;
        }

        Long playerId = ctx.playerId().get();
        ActionResult result = gameService.handleAction(ctx.gameId(), playerId, actionRequest);

        if (result.status() == ActionResult.Status.MOVE_REJECTED) {
            WsBroadcaster.toSession(ctx.session(), WsGameMessageMapper.toWsTextMessage(result));
            return;
        }

        if (result.status() == ActionResult.Status.PROMOTION_REJECTED) {
            WsBroadcaster.toSession(ctx.session(), WsGameMessageMapper.toWsTextMessage(result));
            GameStateValue gameStateValue = gameService.getGameState(ctx.gameId());
            TextMessage rollBackMessage = WsGameMessageMapper.toWsTextMessage(gameStateValue);
            List<WebSocketSession> theGameSessions = gameSessionService.getSessionsForGame(ctx.gameId());
            WsBroadcaster.toAll(theGameSessions, rollBackMessage);
            return;
        }

        // Send moves to all
        List<WebSocketSession> theGameSessions = gameSessionService.getSessionsForGame(ctx.gameId());
        TextMessage playerMoveDiffMessage = WsGameMessageMapper.toWsTextMessage(result);
        WsBroadcaster.toAll(theGameSessions, playerMoveDiffMessage);

        if (result.teamStateChanged()) {
            GameOutcome gameOutcome = gameService.getGameOutcome(ctx.gameId());
            TextMessage teamsWonMessage = WsGameMessageMapper.toWsTextMessage(gameOutcome);
            WsBroadcaster.toAll(theGameSessions, teamsWonMessage);
        }
    }

    public void handleOffer(WsPlayerSession ctx, OfferRequest offerRequest) throws IOException {
        if (ctx.playerId().isEmpty()) {
            WsBroadcaster.toSession(ctx.session(), WsGameMessageMapper.errorMessage("No player id in session"));
            return;
        }

        long playerId = ctx.playerId().get();
        OfferResult offerResult = gameService.handleOfferRequest(ctx.gameId(), playerId, offerRequest);

        OfferResponse offerResponse = new OfferResponse(offerRequest.type(), playerId, offerResult, offerRequest.teamId());
        TextMessage offerResponseMessage = WsGameMessageMapper.toWsTextMessage(offerResponse);

        switch (offerResult) {
            case NOT_ALLOWED, DUPLICATE ->
                    WsBroadcaster.toSession(ctx.session(), offerResponseMessage);
            case STARTED, REJECTED, ACCEPTED, ADDED -> {
                List<WebSocketSession> theGameSessions = gameSessionService.getSessionsForGame(ctx.gameId());
                WsBroadcaster.toAll(theGameSessions, offerResponseMessage);
            }
            default -> { /* no-op */ }
        }

        if (offerResult == OfferResult.ACCEPTED) {
            TextMessage respondMessage;
            if (offerRequest.type() == OfferRequest.Type.DRAW) {
                GameOutcome gameOutcome = gameService.getGameOutcome(ctx.gameId());
                respondMessage = WsGameMessageMapper.toWsTextMessage(gameOutcome);
            } else if (offerRequest.type() == OfferRequest.Type.RESIGN) {
                GameInfo gameInfo = gameService.getGameInfo(ctx.gameId());
                respondMessage = WsGameMessageMapper.toWsTextMessage(gameInfo);
            } else {
                // UNDO
                GameStateValue gameStateValue = gameService.getGameState(ctx.gameId());
                respondMessage = WsGameMessageMapper.toWsTextMessage(gameStateValue);
                List<WebSocketSession> theGameSessions = gameSessionService.getSessionsForGame(ctx.gameId());
                WsBroadcaster.toAll(theGameSessions, respondMessage);

                GameInfo gameInfo = gameService.getGameInfo(ctx.gameId());
                respondMessage = WsGameMessageMapper.toWsTextMessage(gameInfo);
            }
            List<WebSocketSession> theGameSessions = gameSessionService.getSessionsForGame(ctx.gameId());
            WsBroadcaster.toAll(theGameSessions, respondMessage);
        }
    }

    public WsPlayerSession registerSession(WebSocketSession session, int gameId) throws IOException {

        if (!gameService.gameExists(gameId)) {
            log.warn("Session attempted to join non-existent game: {}", gameId);
            session.close(new CloseStatus(CloseStatus.POLICY_VIOLATION.getCode(), "GAME_NOT_FOUND"));
            return null;
        }

        WsPlayerSession playerContext = new WsPlayerSession(session, gameId);

        if (playerContext.playerId().isPresent()) {
            long playerId = playerContext.playerId().get();

            gameSessionService.removePlayerFromAllGames(playerId);

            List<Integer> teamIds = gameService.getPlayerTeamIds(gameId, playerId);
            playerContext.setTeamIds(teamIds);
        }
        gameSessionService.addSession(gameId, session);
        return playerContext;
    }


    public void unregisterSession(WebSocketSession session) {
        Object gameIdObj = session.getAttributes().get("gameId");
        if (gameIdObj == null) {
            return;
        }
        int gameId = Math.toIntExact((Long) gameIdObj);
        gameSessionService.removeSession(gameId, session);
        int gameSessionCount = gameSessionService.getSessionsForGame(gameId).size();
        if (gameSessionCount == 0 && gameService.getGameState(gameId).gameState() == Game.State.OVER)
            gameService.removeGame(gameId);
    }

}
