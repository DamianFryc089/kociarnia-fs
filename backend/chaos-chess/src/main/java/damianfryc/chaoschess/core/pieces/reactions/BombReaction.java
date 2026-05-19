package damianfryc.chaoschess.core.pieces.reactions;

import damianfryc.chaoschess.core.models.StateChange;
import damianfryc.chaoschess.core.pieces.Piece;

import java.util.List;

public class BombReaction implements Reaction {

    @Override
    public void react(Piece attacked, Piece attacker, List<StateChange> changes) {
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                if (x == 1 && y == 1) continue;
                int targetX = attacked.getPosition()[0] - 1 + x;
                int targetY = attacked.getPosition()[1] - 1 + y;

                Piece targetPiece = attacked.getBoard().getPieceAtPosition(new int[]{targetX, targetY});
                if (targetPiece != null) {
                    targetPiece.destroy(attacked, changes);
                }
            }
        }
    }
}
