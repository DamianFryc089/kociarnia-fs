package damianfryc.chaoschess.core.pieces.movesets;

import damianfryc.chaoschess.core.pieces.Piece;

public class RookMoveset implements PieceMoveset {
    public static final String TYPE = "Rook";

    @Override
    public boolean canCaptureAt(Piece piece, int[] target) {
        int[] currentPosition = piece.getPosition();
        if (target[0] == currentPosition[0] && target[1] == currentPosition[1]) {
            return false;
        }
        if (currentPosition[0] == target[0]) {
            int minY = Math.min(currentPosition[1], target[1]);
            int maxY = Math.max(currentPosition[1], target[1]);
            for (int y = minY + 1; y < maxY; y++) {
                if (piece.getBoard().getPieceAtPosition(new int[]{currentPosition[0], y}) != null) {
                    return false;
                }
            }
        } else if (currentPosition[1] == target[1]) {
            int minX = Math.min(currentPosition[0], target[0]);
            int maxX = Math.max(currentPosition[0], target[0]);
            for (int x = minX + 1; x < maxX; x++) {
                if (piece.getBoard().getPieceAtPosition(new int[]{x, currentPosition[1]}) != null) {
                    return false;
                }
            }
        } else {
            return false;
        }
        return true;
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
