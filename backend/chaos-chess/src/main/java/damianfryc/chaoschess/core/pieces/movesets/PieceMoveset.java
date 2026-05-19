package damianfryc.chaoschess.core.pieces.movesets;

import damianfryc.chaoschess.core.models.StateChange;
import damianfryc.chaoschess.core.pieces.Piece;

import java.util.List;

public interface PieceMoveset {
    default boolean canMoveTo(Piece piece, int[] target) {
        return canCaptureAt(piece, target);
    }

    boolean canCaptureAt(Piece piece, int[] target);

    default void executeSpecial(Piece piece, int[] target, List<StateChange> changes) {
    }

    default char getSymbol() {
        return getType().charAt(0);
    }

    String getType();
}