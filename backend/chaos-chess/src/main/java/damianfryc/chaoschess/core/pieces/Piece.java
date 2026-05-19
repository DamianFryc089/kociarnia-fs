package damianfryc.chaoschess.core.pieces;

import damianfryc.chaoschess.core.handlers.PromotionHandler;
import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.StateChange;
import damianfryc.chaoschess.core.models.enums.ChangeType;
import damianfryc.chaoschess.core.pieces.movesets.PieceMoveset;
import damianfryc.chaoschess.core.pieces.reactions.DeathReaction;
import damianfryc.chaoschess.core.pieces.reactions.Reaction;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Getter
public class Piece {

    private final Board board;
    private final int id;
    private final int teamId;
    private int[] position;

    @Setter
    private PromotionHandler promotionHandler = null;

    @Setter
    @NotEmpty
    private List<PieceMoveset> pieceMovesets;

    @Setter
    private List<Reaction> reactions = List.of(new DeathReaction());
    private boolean isDestroyed = false;
    private int moveCount = 0;
    private int specialCounter = 0;

    public Piece(Board board, int[] position, int id, int teamId) {
        this.board = board;
        this.position = position;
        this.id = id;
        this.teamId = teamId;
    }

    public List<StateChange> makeMove(int[] newPosition) {
        List<StateChange> changes = new ArrayList<>();
        Piece target = board.getPieceAtPosition(newPosition);

        for (PieceMoveset moveset : pieceMovesets) {
            if (canExecute(moveset, newPosition, target)) {
                int[] oldPos = this.position;
                changes.add(new StateChange(ChangeType.MOVE, oldPos, newPosition, this.getId()));

                // Normal attack
                if (target != null && target != this) {
                    target.destroy(this, changes);
                }

                // Special attack/move
                moveset.executeSpecial(this, newPosition, changes);

                // Normal move
                board.removePiece(oldPos);
                board.setPiece(newPosition, this);
                this.position = newPosition;
                this.moveCount++;

                return changes;
            }
        }
        return changes;
    }

    private boolean canExecute(PieceMoveset moveset, int[] targetPos, Piece targetPiece) {
        if (targetPiece == null) {
            return moveset.canMoveTo(this, targetPos);
        } else {
            return targetPiece.getTeamId() != this.teamId && moveset.canCaptureAt(this, targetPos);
        }
    }

    // Used when performing special actions that move through pieces in different move patterns
    public List<StateChange> forceMove(int[] newPosition) {
        List<StateChange> changes = new ArrayList<>();
        int[] oldPos = this.position;
        changes.add(new StateChange(ChangeType.MOVE, oldPos, newPosition, this.getId()));

        // Force attack
        Piece target = board.getPieceAtPosition(newPosition);
        if (target != null && target != this) {
            target.destroy(this, changes);
        }

        // Normal move
        board.removePiece(oldPos);
        board.setPiece(newPosition, this);
        this.position = newPosition;
        this.moveCount++;

        return changes;
    }

    public void nullPosition()
    {
        this.position = null;
    }

    // Used only by game environment
    public void setPosition(int[] newPosition) {
        int[] oldPos = this.position;

        if (newPosition == null) {
            board.removePiece(oldPos);
            this.position = null;
            return;
        }

        if (Arrays.equals(oldPos, newPosition))
            return;

        Piece target = board.getPieceAtPosition(newPosition);
        if (target != null && target != this) {
            target.setPosition(null);
        }

        board.removePiece(oldPos);
        board.setPiece(newPosition, this);
        this.position = newPosition;
    }

    public void passiveUpdate() {
        specialCounter++;
    }

    public void passiveUpdateReverse() {
        specialCounter--;
    }

    public void rewindMoveCount() {
        this.moveCount--;
    }

    public void resetSpecialCounter(){ specialCounter = 0;}

    public void rewindRemoveStatus() {
        if (isDestroyed())
            isDestroyed = false;
    }

    public char getSymbol() {
        char symbol = pieceMovesets.getFirst().getSymbol();
        return teamId == 0 ? Character.toUpperCase(symbol) : Character.toLowerCase(symbol);
    }

    public String getType() {
        if (pieceMovesets.size() == 1) return pieceMovesets.getFirst().getType();
        return pieceMovesets.stream()
                .map(PieceMoveset::getType)
                .sorted()
                .reduce((a, b) -> a + "+" + b)
                .orElse("Unknown");
    }

    public void destroy(Piece attacker, List<StateChange> changes) {
        destroy(attacker, false, changes);
    }

    public void destroy(Piece attacker, boolean silent, List<StateChange> changes) {
        if (isDestroyed) return;
        isDestroyed = true;
        if (silent) {
            new DeathReaction().react(this, attacker, changes);
        } else {
            for (Reaction reaction : reactions) {
                reaction.react(this, attacker, changes);
            }
        }
    }

    public int[] teamRotate(int[] target) {
        int x = target[0];
        int y = target[1];
        int width = board.getWidth();
        int height = board.getHeight();

        return switch (teamId) {
            case 1 -> new int[]{width - 1 - x, height - 1 - y};
            case 2 -> new int[]{width - 1 - y, x};
            case 3 -> new int[]{y, height - 1 - x};
            default -> target;
        };
    }

    public int[] teamUnrotate(int[] target) {
        int x = target[0];
        int y = target[1];
        int width = board.getWidth();
        int height = board.getHeight();

        return switch (teamId) {
            case 1 -> new int[]{width - 1 - x, height - 1 - y};
            case 2 -> new int[]{y, height - 1 - x};
            case 3 -> new int[]{width - 1 - y, x};
            default -> target;
        };
    }

    public int[] teamRotateRelative(int[] target) {
        int dc = target[0];
        int dr = target[1];
        int rotatedC;
        int rotatedR;

        switch (teamId) {
            case 1 -> { // 180 degrees
                rotatedR = -dr;
                rotatedC = -dc;
            }
            case 2 -> { // 90 degrees
                rotatedR = dc;
                rotatedC = -dr;
            }
            case 3 -> { // 270 degrees
                rotatedR = -dc;
                rotatedC = dr;
            }
            default -> { // Team 0 - no rotation
                rotatedR = dr;
                rotatedC = dc;
            }
        }
        return new int[]{rotatedC, rotatedR};
    }

    public int[] teamUnrotateRelative(int[] target) {
        int dc = target[0];
        int dr = target[1];
        int rotatedC;
        int rotatedR;

        switch (teamId) {
            case 1 -> { // 180 degrees
                rotatedR = -dr;
                rotatedC = -dc;
            }
            case 2 -> { // 90 degrees
                rotatedR = -dc;
                rotatedC = dr;
            }
            case 3 -> { // 270 degrees
                rotatedR = dc;
                rotatedC = -dr;
            }
            default -> { // Team 0 - no rotation
                rotatedR = dr;
                rotatedC = dc;
            }
        }
        return new int[]{rotatedC, rotatedR};
    }

    public int[] getRelative(int[] target) {
        return new int[]{target[0] - position[0], target[1] - position[1]};
    }

    public int[] getBoardSizesRotated() {
        int[] sizes = new int[]{board.getWidth(), board.getHeight()};
        return switch (teamId) {
            case 2, 3 -> new int[]{board.getHeight(), board.getWidth()};
            default -> sizes;
        };
    }

    @Override
    public String toString() {
        return getType() + "@" + id;
    }
}
