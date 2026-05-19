package damianfryc.chaoschess.core.pieces.movesets;

import damianfryc.chaoschess.core.pieces.Piece;

public class BishopMoveset implements PieceMoveset {
    public static final String TYPE = "Bishop";

    @Override
    public boolean canCaptureAt(Piece piece, int[] target) {
        int[] current = piece.getPosition();
        int dx = target[0] - current[0];
        int dy = target[1] - current[1];

        if (Math.abs(dx) != Math.abs(dy) || dx == 0) {
            return false;
        }

        int stepX = dx > 0 ? 1 : -1;
        int stepY = dy > 0 ? 1 : -1;
        int x = current[0] + stepX;
        int y = current[1] + stepY;

        while (x != target[0] && y != target[1]) {
            if (piece.getBoard().getPieceAtPosition(new int[]{x, y}) != null) {
                return false;
            }
            x += stepX;
            y += stepY;
        }

        return true;
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
