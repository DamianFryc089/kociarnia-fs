package damianfryc.chaoschess.core;

import damianfryc.chaoschess.core.handlers.GameTimer;
import damianfryc.chaoschess.core.handlers.OfferHandler;
import damianfryc.chaoschess.core.handlers.PromotionHandler;
import damianfryc.chaoschess.core.models.*;
import damianfryc.chaoschess.core.models.enums.ChangeType;
import damianfryc.chaoschess.core.models.enums.OfferResult;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.movesets.KingMoveset;
import damianfryc.chaoschess.core.pieces.movesets.PieceMoveset;
import damianfryc.chaoschess.core.rules.EndCondition;
import damianfryc.chaoschess.core.rules.NoSpecificPieceEndCondition;
import damianfryc.chaoschess.core.rules.OneTeamLeftEndCondition;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


@Slf4j
public class Game implements GameContext {

    public enum State {
        OVER, RUNNING, STOPPED
    }

    @Getter
    private final String name;

    @Getter
    public final Board board;

    @Getter
    private State state = State.STOPPED;

    @Getter
    private int turn = 0;

    @Getter
    private int turnIndex = 0;

    private final List<Team> teams;


    private final List<TurnOrderEntry> turnOrder = new ArrayList<>();

    private final List<StateChange> changeHistory = new ArrayList<>();


    @Getter
    private final GameTimer timer;
    private final OfferHandler offerHandler;
    private final PromotionHandler promotionHandler;

    private final EndCondition endCondition;
    private final EndCondition oneTeamLeftEndCondition = new OneTeamLeftEndCondition(this);


    public Game(Board board, List<Team> teams, String name) {
        this.board = board;
        this.teams = teams;
        this.name = name;
        this.promotionHandler = new PromotionHandler();
        board.getPieces().forEach(piece -> piece.setPromotionHandler(promotionHandler));
        setTurnOrder();

        this.timer = new GameTimer(this, teams.getFirst().getRemainingTimeMillis());
        this.offerHandler = new OfferHandler(this, teams.size());
        this.endCondition = new NoSpecificPieceEndCondition(this, new KingMoveset());
    }

    public synchronized ActionResult processMove(Long playerId, int[] from, int[] to) {

        if (promotionHandler.movesPresent()) {
            from = promotionHandler.getLastPlayerFrom();
            to = promotionHandler.getLastPlayerTo();
        }

        if (state == State.OVER)
            return ActionResult.errorResult("Game is over");

        if (!Objects.equals(getCurrentPlayer().playerId, playerId))
            return ActionResult.errorResult("Not your turn");

        if (from == null || from.length == 0 || to == null || to.length == 0)
            return ActionResult.errorResult("No move values");

        Piece piece = board.getPieceAtPosition(from);
        if (piece == null)
            return ActionResult.errorResult("No piece at the from position");

        List<Integer> playerTeamIds = getPlayerTeamIds(playerId);
        if (!playerTeamIds.contains(piece.getTeamId()))
            return ActionResult.errorResult("You cannot move a piece from a team you are not part of");

        if (piece.getTeamId() != getCurrentTeamId())
            return ActionResult.errorResult("You cannot move a piece from a team that is not currently active");

        boolean teamTimeReachedZero = timer.tick();
        if (teamTimeReachedZero)
            return ActionResult.errorResultNoTime("Your time reached zero");

        List<StateChange> changes = piece.makeMove(to);
        if (changes.isEmpty())
            return ActionResult.errorResult("Invalid move for the piece");

        Long[] teamTimeMillis = timer.getTimeLeftForTeams();

        state = State.RUNNING;

        changes.forEach(change -> change.setTurn(turn));
        changeHistory.addAll(changes);

        endCondition.evaluate(board);
        changes = getChangesForTurn(turn);


        if (state == State.OVER)
            return new ActionResult(ActionResult.Status.MOVE_ACCEPTED,
                    true, playerId, turnIndex, "Move accepted",
                    changes, teamTimeMillis);

        incrementTurnAndAdvance();

        board.getPieces(piece.getTeamId()).forEach(Piece::passiveUpdate);

        Optional<StateChange> needPromotion = changes.stream()
                .filter(change -> change.getType() == ChangeType.NEED_PROMOTION)
                .findFirst();

        if (needPromotion.isPresent()) {
            int idx = changes.indexOf(needPromotion.get());
            if (idx == promotionHandler.getLastNeedPromotionIndex()) {
                rewindTurn(turn - 1);
                promotionHandler.clearPromotions();
                return ActionResult.errorPromotionResult("Same need promotion repeated");
            }

            List<StateChange> changesToPromotion = changes.subList(0, idx + 1);

            int teamId = board.getPieceById(needPromotion.get().getPieceId()).getTeamId();
            Long playerToPromote = teams.get(teamId).getPlayers().getFirst();
            promotionHandler.recordPendingPromotion(from, to, idx, playerToPromote);
            rewindTurn(turn - 1);
            return new ActionResult(ActionResult.Status.NEED_PROMOTION,
                    false, playerId, turnIndex, "Need Promotion",
                    changesToPromotion, teamTimeMillis);
        }

        changes = changes.subList(Math.max(promotionHandler.getLastNeedPromotionIndex(), 0), changes.size());

        promotionHandler.clearPromotions();
        return new ActionResult(ActionResult.Status.MOVE_ACCEPTED,
                false, playerId, turnIndex, "Move accepted",
                changes, teamTimeMillis);
    }

    public synchronized ActionResult processPromotion(Long playerId, String promotionString) {
        if (state == State.OVER)
            return ActionResult.errorResult("Game is over");

        boolean isCorrectPlayer = Objects.equals(promotionHandler.getRequiredPromotionPlayerId(), playerId);
        if (!isCorrectPlayer)
            return ActionResult.errorResult("Not your piece promotion");

        promotionHandler.addPlayerPromotionPiece(promotionString);
        return processMove(playerId, promotionHandler.getLastPlayerFrom(), promotionHandler.getLastPlayerTo());
    }

    public void forceDraw() {
        for (Team team : teams) {
            if (team.getStatus() == Team.Status.PLAYING)
                team.setStatus(Team.Status.DREW);
        }
        state = State.OVER;
    }

    public List<Team> getTeamsCopy() {
        return List.copyOf(teams);
    }

    @Override
    public List<Team> getTeams() {
        return teams;
    }

    public List<TurnOrderEntry> getTurnOrderCopy() {
        return List.copyOf(turnOrder);
    }

    public List<StateChange> getChangeHistoryCopy() {
        return List.copyOf(changeHistory);
    }


    public List<Long> getTeamPlayers(int teamId) {
        return teams.get(teamId).getPlayers();
    }

    public synchronized boolean applyTeamStatusChange(int teamId, Team.Status newStatus) {
        if (teams.get(teamId).getStatus() != newStatus) {
            changeHistory.add(new StateChange(teams.get(teamId), newStatus).setTurn(turn));
            teams.get(teamId).setStatus(newStatus);
        }

        updatePlayingPlayers();

        if (newStatus == Team.Status.WON || newStatus == Team.Status.DREW) {
            state = State.OVER;
            return true;
        }

        return oneTeamLeftEndCondition.evaluate(board);
    }

    public synchronized void rewindTurn(int undoneTurn) {
        doRewindTurn(undoneTurn);
    }

    public synchronized void incrementTurnAndAdvance() {
        turn++;
        moveTurnIndex(1);
    }

    public TurnOrderEntry getCurrentPlayer() {
        return turnOrder.get(turnIndex);
    }


    public int getCurrentTeamId() {
        return turnOrder.get(turnIndex).teamId;
    }

    public List<Long> getPlayingPlayers() {
        return turnOrder.stream()
                .filter(mem -> mem.playing)
                .map(mem -> mem.playerId)
                .distinct()
                .toList();
    }

    public List<Integer> getPlayerTeamIds(Long playerId) {
        List<Integer> playerTeamIds = new ArrayList<>();
        for (Team team : teams) {
            if (team.getPlayers().contains(playerId)) {
                playerTeamIds.add(team.getId());
            }
        }
        return playerTeamIds;
    }

    public OfferResult handleOffer(long playerId, OfferRequest offer) {
        return offerHandler.handleOffer(playerId, offer);
    }


    private void updatePlayingPlayers() {
        for (TurnOrderEntry turnOrderEntry : turnOrder) {
            for (Team team : teams) {
                if (turnOrderEntry.teamId == team.getId()) {
                    turnOrderEntry.playing = team.getStatus() != Team.Status.LOST;
                    break;
                }
            }
        }
    }


    private void moveTurnIndex(int direction) {
        int size = turnOrder.size();
        for (int i = 0; i < size; i++) {
            turnIndex = (turnIndex + direction + size) % size;
            if (turnOrder.get(turnIndex).playing)
                return;
        }

        // no playing entries found
        state = State.OVER;
    }

    private void doRewindTurn(int undoneTurn) {

        List<StateChange> lastTurn = changeHistory.stream()
                .filter(sc -> sc.getTurn() != null && sc.getTurn() == undoneTurn)
                .toList();

        boolean teamLostNotCapture = lastTurn.getFirst().getType() == ChangeType.TEAM_STATUS;

        if (turn > 0 && !teamLostNotCapture) {
            turn--;
            moveTurnIndex(-1);
        }


        Optional<StateChange> firstPieceChange = lastTurn.stream()
                .filter(sc -> sc.getType() != ChangeType.TEAM_STATUS)
                .findFirst();

        if (firstPieceChange.isPresent()) {
            Piece movedPiece = board.getPieceById(firstPieceChange.get().getPieceId());
            board.getPieces(movedPiece.getTeamId()).forEach(Piece::passiveUpdateReverse);
        }

        // Revert in reverse order to preserve dependencies between changes.
        for (int i = lastTurn.size() - 1; i >= 0; i--) {
            StateChange sc = lastTurn.get(i);

            switch (sc.getType()) {
                case MOVE -> {
                    Piece targetedPiece = board.getPieceById(sc.getPieceId());
                    Piece pieceToTake = board.getPieceAtPosition(sc.getPositionTo());
                    if (pieceToTake == targetedPiece)
                        pieceToTake.setPosition(null);

                    targetedPiece.setPosition(sc.getPositionFrom());
                    targetedPiece.rewindMoveCount();
                }
                case REMOVE -> {
                    Piece targetedPiece = board.getPieceById(sc.getPieceId());
                    Piece pieceThatDestroyed = board.getPieceAtPosition(sc.getPositionFrom());
                    if (pieceThatDestroyed != null)
                        pieceThatDestroyed.setPosition(null);

                    targetedPiece.setPosition(sc.getPositionFrom());
                    targetedPiece.rewindRemoveStatus();
                }
                case PROMOTION -> {
                    Piece targetedPiece = board.getPieceById(sc.getPieceId());
                    List<PieceMoveset> pieceMovesets = promotionHandler.getMovesets(sc.getPromotionFrom());
                    targetedPiece.setPieceMovesets(pieceMovesets);
                }
                case NEED_PROMOTION -> {
                    // No changes
                }
                case TEAM_STATUS -> teams.get(sc.getTeamId()).setStatus(sc.getTeamStatusFrom());
                default -> throw new IllegalStateException("Unsupported undo type: " + sc.getType());
            }
        }

        for (Team team : teams) {
            team.clearStatusChange();
        }

        updatePlayingPlayers();

        if (turn > 0 && teamLostNotCapture) {
            turn--;
            moveTurnIndex(-1);
        }

        offerHandler.clearVotes();
        changeHistory.removeIf(sc -> sc.getTurn() != null && sc.getTurn() == undoneTurn);
    }

    private void setTurnOrder() {
        turnOrder.clear();
        int maxPlayersInTeam = 0;
        for (Team team : teams) {
            maxPlayersInTeam = Math.max(maxPlayersInTeam, team.getPlayers().size());
        }

        for (int i = 0; i < maxPlayersInTeam; i++) {
            for (Team team : teams) {
                List<Long> players = team.getPlayers();
                if (i < players.size()) {
                    Long playerId = players.get(i);
                    turnOrder.add(new TurnOrderEntry(playerId, team.getId(), true));
                }
            }
        }
    }

    public synchronized ActionResult getLastTurnActionResult() {
        int turnToGet = state == State.OVER ? this.turn : this.turn - 1;
        List<StateChange> lastChanges = getChangesForTurn(turnToGet);

        boolean teamStatusChanged = lastChanges.stream().anyMatch(sc -> sc.getType() == ChangeType.TEAM_STATUS);
        return new ActionResult(ActionResult.Status.GAME_INFO,
                teamStatusChanged, null, turnIndex, "Last action result",
                lastChanges, timer.getTimeLeftForTeams());
    }

    private List<StateChange> getChangesForTurn(int turn) {
        return changeHistory.stream()
                .filter(sc -> sc.getTurn() != null && sc.getTurn() == turn)
                .toList();
    }
}
