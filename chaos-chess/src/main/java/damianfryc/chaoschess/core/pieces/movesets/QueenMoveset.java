package damianfryc.chaoschess.core.pieces.movesets;

import damianfryc.chaoschess.core.pieces.Piece;

import java.util.List;

public class QueenMoveset implements PieceMoveset {
    public static final String TYPE = "Queen";

    private final List<PieceMoveset> movesets;

    public QueenMoveset() {
        this.movesets = List.of(
                new RookMoveset(),
                new BishopMoveset()
        );
    }

    @Override
    public boolean canCaptureAt(Piece piece, int[] target) {
        return movesets.stream().
                anyMatch(ms -> ms.canCaptureAt(piece, target));
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
