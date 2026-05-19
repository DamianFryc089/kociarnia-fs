package damianfryc.chaoschess.core.pieces.reactions;

import damianfryc.chaoschess.core.models.StateChange;
import damianfryc.chaoschess.core.models.enums.ChangeType;
import damianfryc.chaoschess.core.pieces.Piece;

import java.util.List;

public class DeathReaction implements Reaction {
    @Override
    public void react(Piece attacked, Piece attacker, List<StateChange> changes) {
        attacked.getBoard().removePiece(attacked.getPosition());
        changes.add(new StateChange(ChangeType.REMOVE, attacked.getPosition(), null, null, null, attacked.getId()));
        attacked.nullPosition();
    }
}
