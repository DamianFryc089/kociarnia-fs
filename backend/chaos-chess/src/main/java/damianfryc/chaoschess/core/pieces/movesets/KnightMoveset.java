package damianfryc.chaoschess.core.pieces.movesets;

import damianfryc.chaoschess.core.pieces.Piece;

public class KnightMoveset implements PieceMoveset {
    public static final String TYPE = "Knight";

    @Override
    public boolean canCaptureAt(Piece piece, int[] target) {
        int[] currentPosition = piece.getPosition();
        int dx = Math.abs(target[0] - currentPosition[0]);
        int dy = Math.abs(target[1] - currentPosition[1]);
        return (dx == 2 && dy == 1) || (dx == 1 && dy == 2);
    }

    @Override
    public String getType() {
        return TYPE;
    }

}
