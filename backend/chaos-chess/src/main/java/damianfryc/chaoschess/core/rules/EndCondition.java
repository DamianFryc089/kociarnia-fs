package damianfryc.chaoschess.core.rules;

import damianfryc.chaoschess.core.GameContext;
import damianfryc.chaoschess.core.models.Board;

public abstract class EndCondition {
    protected final GameContext ctx;

    protected EndCondition(GameContext context) {
        this.ctx = context;
    }

    /**
     * Checks if the game has ended and updates team statuses accordingly.
     *
     * @return true if the game has ended, false otherwise.
     */
    public abstract boolean evaluate(Board board);
}
