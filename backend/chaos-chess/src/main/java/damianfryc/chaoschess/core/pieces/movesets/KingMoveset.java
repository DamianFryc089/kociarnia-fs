package damianfryc.chaoschess.core.pieces.movesets;

import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.StateChange;
import damianfryc.chaoschess.core.pieces.Piece;

import java.util.List;

public class KingMoveset implements PieceMoveset {
    public static final String TYPE = "King";

    @Override
    public boolean canCaptureAt(Piece piece, int[] target) {
        int[] relative = piece.getRelative(target);
        int[] rotated = piece.teamRotateRelative(relative);

        int dx = rotated[0];
        int dy = rotated[1];

        if (Math.abs(dx) <= 1 && Math.abs(dy) <= 1) {
            return true;
        }

        return canCastle(piece, rotated);
    }

    private boolean canCastle(Piece king, int[] moveRel) {
        if (Math.abs(moveRel[0]) != 2) {
            return false;
        }

        if (king.getMoveCount() != 0)
            return false;

        Board board = king.getBoard();

        int rookColRot = moveRel[0] > 0 ? king.getBoardSizesRotated()[0] - 1 : 0;
        int[] rookPos = king.teamUnrotate(new int[]{rookColRot, 0});

        Piece rook = board.getPieceAtPosition(rookPos);
        if (rook == null || !rook.getType().equals("Rook") || rook.getTeamId() != king.getTeamId()) {
            return false;
        }

        int[] kingPosRot = king.teamRotate(king.getPosition());
        int min = Math.min(kingPosRot[0], rookColRot) + 1;
        int max = Math.max(kingPosRot[0], rookColRot) - 1;
        for (int c = min; c <= max; c++) {
            int[] pos = king.teamUnrotate(new int[]{c, kingPosRot[1]});
            if (board.getPieceAtPosition(pos) != null) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void executeSpecial(Piece king, int[] target, List<StateChange> changes) {
        int[] relative = king.getRelative(target);
        int[] moveRel = king.teamRotateRelative(relative);

        if (Math.abs(moveRel[0]) != 2) {
            return;
        }

        Board board = king.getBoard();
        int rookColRot = moveRel[0] > 0 ? king.getBoardSizesRotated()[0] - 1 : 0;
        int[] rookPos = king.teamUnrotate(new int[]{rookColRot, 0});

        Piece rook = board.getPieceAtPosition(rookPos);

        int[] kingPosRot = king.teamRotate(king.getPosition());
        int[] newRookPosRot = new int[]{kingPosRot[0] + moveRel[0] / 2, kingPosRot[1]};

        List<StateChange> rookChanges = rook.forceMove(king.teamUnrotate(newRookPosRot));
        changes.addAll(rookChanges);
    }

    @Override
    public String getType() {
        return TYPE;
    }
}


