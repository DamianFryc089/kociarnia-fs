package damianfryc.chaoschess.server.games.dto;

import damianfryc.chaoschess.core.models.Game;

public record GameStateValue(
        Game.State gameState,
        Integer currentTurn,
        Integer turnPointer,
        String[][] board
) {
}
