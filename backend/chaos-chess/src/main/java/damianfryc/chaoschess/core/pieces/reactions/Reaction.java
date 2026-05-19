package damianfryc.chaoschess.core.pieces.reactions;

import damianfryc.chaoschess.core.models.StateChange;
import damianfryc.chaoschess.core.pieces.Piece;

import java.util.List;

public interface Reaction {
    void react(Piece attacked, Piece attacker, List<StateChange> changes);
}
