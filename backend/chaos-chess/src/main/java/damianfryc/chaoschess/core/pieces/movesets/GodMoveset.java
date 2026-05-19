package damianfryc.chaoschess.core.pieces.movesets;

import damianfryc.chaoschess.core.pieces.Piece;

public class GodMoveset implements PieceMoveset {
    public static final String TYPE = "God";

    @Override
    public boolean canCaptureAt(Piece piece, int[] target) {
        return true;
    }


    @Override
    public String getType() {
        return TYPE;
    }
}
