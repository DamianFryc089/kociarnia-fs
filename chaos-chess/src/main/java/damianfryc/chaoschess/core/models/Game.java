package damianfryc.chaoschess.core.models;

import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.movesets.PieceMoveset;
import damianfryc.chaoschess.core.rules.EndDetector;
import damianfryc.chaoschess.core.rules.NoKingEndDetector;
import damianfryc.chaoschess.core.rules.OneTeamLeftEndDetector;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.*;


@Slf4j
public class Game {

    public enum State {
        OVER, RUNNING, STOPPED
    }

    public final String name;
    public final Board board;
    private final PromotionHandler promotionHandler;
    @Getter
    private State state = State.STOPPED;
    @Getter
    private int turn = 0;
    @Getter
    private int turnIndex = 0;

    public final List<Team> teams;

    private final List<TurnOrderEntry> turnOrder = new ArrayList<>();

    public List<TurnOrderEntry> getTurnOrder() {
        return List.copyOf(turnOrder);
    }

    private final List<StateChange> changeHistory = new ArrayList<>();

    public List<StateChange> getChangeHistory() {
        return List.copyOf(changeHistory);
    }

    private final Set<Long> playersDraw = new HashSet<>();
    private final Set<Long> playersUndo = new HashSet<>();
//    private final EndDetector endDetector = new NoPiecesEndDetector();
    private final EndDetector endDetector = new NoKingEndDetector();

    public Game(Board board, List<Team> teams, String name) {
        this.board = board;
        this.teams = teams;
        this.name = name;
        this.promotionHandler = new PromotionHandler();
        board.getPieces().forEach(piece -> piece.setPromotionHandler(promotionHandler));
        setTurnOrder();
    }

    public ActionResult processMove(Long playerId, int[] from, int[] to) {

        if (promotionHandler.movesPresent()) {
            from = promotionHandler.lastPlayerFrom;
            to = promotionHandler.lastPlayerTo;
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
            return ActionResult.errorResult("You cannot move a piece from your own team");

        if (piece.getTeamId() != getCurrentTeamId())
            return ActionResult.errorResult("You cannot move a piece from a team that is not currently active");

        List<StateChange> changes = piece.makeMove(to);
        if (changes.isEmpty())
            return ActionResult.errorResult("Invalid move for the piece");


        state = State.RUNNING;

        boolean teamStatusChanged = endDetector.evaluateTeamStatuses(board, teams);
        if (teamStatusChanged && !getTeamsWon().isEmpty())
            state = State.OVER;

        changes.forEach(change -> change.setTurn(turn));
        changeHistory.addAll(changes);

        updatePlayingPlayers();
        turn++;

        moveTurnIndex();

        board.getPieces(piece.getTeamId()).forEach(Piece::passiveUpdate);

        Optional<StateChange> needPromotion = changes.stream()
                .filter(change -> change.getType() == ChangeType.NEED_PROMOTION)
                .findFirst();

        if (needPromotion.isPresent()) {
            int idx = changes.indexOf(needPromotion.get());
            if (idx == promotionHandler.lastNeedPromotionIndex) {
                rewindTurn(turn - 1);
                promotionHandler.clearPromotions();
                return ActionResult.errorPromotionResult("Same need promotion repeated");
            }

            List<StateChange> changesToPromotion = changes.subList(0, idx + 1);
            promotionHandler.lastNeedPromotionIndex = idx;
            promotionHandler.lastPlayerTo = to;
            promotionHandler.lastPlayerFrom = from;
            int teamId = board.getPieceById(needPromotion.get().getPieceId()).getTeamId();
            Long playerToPromote = teams.get(teamId).getPlayers().getFirst();
            piece.getPromotionHandler().addPlayerToPromote(playerToPromote);
            rewindTurn(turn - 1);
            return new ActionResult(ActionResult.Status.NEED_PROMOTION, teamStatusChanged, playerId, turnIndex, "Need Promotion", changesToPromotion);
        }

        changes = changes.subList(Math.max(promotionHandler.lastNeedPromotionIndex, 0), changes.size());

        promotionHandler.clearPromotions();
        return new ActionResult(ActionResult.Status.MOVE_ACCEPTED, teamStatusChanged, playerId, turnIndex, "Move accepted", changes);
    }

    public ActionResult processPromotion(Long playerId, String promotionString) {
        if (state == State.OVER)
            return ActionResult.errorResult("Game is over");

        boolean isCorrectPlayer = Objects.equals(promotionHandler.getRequiredPromotionPlayerId(), playerId);
        if (!isCorrectPlayer)
            return ActionResult.errorResult("Not your piece promotion");

        promotionHandler.addPlayerPromotionPiece(promotionString);
        return processMove(playerId, promotionHandler.lastPlayerFrom, promotionHandler.lastPlayerTo);
    }

    private void moveTurnIndex() {
        do
            turnIndex = (turnIndex + 1) % turnOrder.size();
        while (!turnOrder.get(turnIndex).playing);
    }

    public TurnOrderEntry getCurrentPlayer() {
        return turnOrder.get(turnIndex);
    }

    public Integer getCurrentTeamId() {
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

    public List<Integer> getTeamsWon() {
        List<Integer> teamsWon = new ArrayList<>();
        for (Team team : teams) {
            if (team.getStatus() == Team.Status.WON)
                teamsWon.add(team.getId());
        }
        return teamsWon;
    }

    public List<Integer> getTeamsLostThisTurn() {
        List<Integer> teamsLost = new ArrayList<>();
        for (Team team : teams) {
            if (team.isStatusChanged() && team.getStatus() == Team.Status.LOST)
                teamsLost.add(team.getId());
        }
        return teamsLost;
    }

    public List<Integer> getTeamsDrew() {
        List<Integer> teamsDrew = new ArrayList<>();
        for (Team team : teams) {
            if (team.getStatus() == Team.Status.DREW)
                teamsDrew.add(team.getId());
        }
        return teamsDrew;
    }


    public boolean handleResign(Long playerId) {
        TurnOrderEntry current = getCurrentPlayer();
        if (current.playerId != playerId) return false;

        long replacementPlayerId = -1L;
        for (TurnOrderEntry member : turnOrder) {
            if (member.playing && member.teamId == current.teamId && member.playerId != current.playerId) {
                replacementPlayerId = member.playerId;
                break;
            }
        }

        if (replacementPlayerId == -1L) {
            teams.get(current.teamId).setStatus(Team.Status.LOST);

            for (TurnOrderEntry member : turnOrder)
                if (member.equals(current))
                    member.playing = false;

            if (new OneTeamLeftEndDetector().evaluateTeamStatuses(board, teams))
                state = State.OVER;
            else moveTurnIndex();
            return true;
        }

        for (TurnOrderEntry member : turnOrder)
            if (member.equals(current))
                member.playerId = replacementPlayerId;

        return true;
    }

    private boolean cannotHandleOffer(long playerId, List<Long> playingPlayers) {
        return state == State.OVER || turn == 0 || !playingPlayers.contains(playerId);
    }

    public OfferResult handleOffer(long playerId, OfferRequest.Type type, boolean isRejection) {
        // Only currently active players can interact with offers.
        List<Long> playingPlayers = getPlayingPlayers();
        if (cannotHandleOffer(playerId, playingPlayers)) return OfferResult.NOT_ALLOWED;


        if (type == OfferRequest.Type.RESIGN) {
            return handleResign(playerId) ? OfferResult.ACCEPTED : OfferResult.NOT_ALLOWED;
        }

        // Each offer type has its own voter set (draw vs undo).
        Set<Long> voters = getOfferVoters(type);

        if (isRejection) {
            // You can reject only when an offer is currently active.
            if (voters.isEmpty()) return OfferResult.NOT_ALLOWED;
            voters.clear();
            return OfferResult.REJECTED;
        }

        // Add current player's vote; duplicate vote is not allowed.
        boolean added = voters.add(playerId);
        if (!added) return OfferResult.DUPLICATE;

        // Offer is accepted only when all currently playing users voted for it.
        if (voters.containsAll(playingPlayers)) {
            applyAcceptedOffer(type);
            voters.clear(); // reset offer state after acceptance
            return OfferResult.ACCEPTED;
        }

        // First vote starts offer, later votes only extend support.
        return voters.size() == 1 ? OfferResult.STARTED : OfferResult.ADDED;
    }

    private Set<Long> getOfferVoters(OfferRequest.Type type) {
        return switch (type) {
            case DRAW -> playersDraw;
            case UNDO -> playersUndo;
            case RESIGN -> throw new RuntimeException("Resign should be processed before this block.");
        };
    }

    private void applyAcceptedOffer(OfferRequest.Type type) {
        if (type == OfferRequest.Type.DRAW) {
            // Mark all still-playing teams as draw and finish game.
            teams.stream()
                    .filter(team -> team.getStatus() == Team.Status.PLAYING)
                    .forEach(team -> team.setStatus(Team.Status.DREW));
            state = State.OVER;
        } else if (type == OfferRequest.Type.UNDO) {
            // Remove state changes from previous turn.
            promotionHandler.clearPromotions();
            int undoneTurn = turn - 1;
            rewindTurn(undoneTurn);
        }
    }

    private void rewindTurn(int undoneTurn) {
        List<StateChange> lastTurn = changeHistory.stream()
                .filter(sc -> sc.getTurn() != null && sc.getTurn() == undoneTurn)
                .toList();

        Piece movedPiece = board.getPieceById(lastTurn.getFirst().getPieceId());
        board.getPieces(movedPiece.getTeamId()).forEach(Piece::passiveUpdateReverse);

        // Revert in reverse order to preserve dependencies between changes.
        for (int i = lastTurn.size() - 1; i >= 0; i--) {
            StateChange sc = lastTurn.get(i);
            Piece targetedPiece = board.getPieceById(sc.getPieceId());

            switch (sc.getType()) {
                case MOVE -> {
                    Piece pieceToTake = board.getPieceAtPosition(sc.getPositionTo());
                    if (pieceToTake == targetedPiece)
                        pieceToTake.setPosition(null);

                    targetedPiece.setPosition(sc.getPositionFrom());
                    targetedPiece.rewindMoveCount();
                }
                case REMOVE -> {
                    Piece pieceThatDestroyed = board.getPieceAtPosition(sc.getPositionFrom());
                    if (pieceThatDestroyed != null)
                        pieceThatDestroyed.setPosition(null);

                    targetedPiece.setPosition(sc.getPositionFrom());
                    targetedPiece.rewindRemoveStatus();
                }
                case PROMOTION -> {
                    List<PieceMoveset> pieceMovesets = promotionHandler.getMovesets(sc.getPromotionFrom());
                    targetedPiece.setPieceMovesets(pieceMovesets);
                }
                case NEED_PROMOTION -> {
                    // No changes
                }
                default -> throw new IllegalStateException("Unsupported undo type: " + sc.getType());
            }
        }

        if (turn > 0) {
            turn--;
            do
                turnIndex = (turnIndex - 1 + turnOrder.size()) % turnOrder.size();
            while (!turnOrder.get(turnIndex).playing);
        }
        changeHistory.removeIf(sc -> sc.getTurn() != null && sc.getTurn() == undoneTurn);

    }

    private void updatePlayingPlayers() {
        for (TurnOrderEntry turnOrderEntry : turnOrder) {
            if (!turnOrderEntry.playing) continue;
            for (Team team : teams) {
                if (turnOrderEntry.teamId == team.getId() && team.getStatus() == Team.Status.LOST) {
                    turnOrderEntry.playing = false;
                    break;
                }
            }
        }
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
}
