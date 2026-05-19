package damianfryc.chaoschess.server.games.dto;

import damianfryc.chaoschess.core.Game;
import damianfryc.chaoschess.core.models.TurnOrderEntry;

import java.util.List;

/**
 * This record represents the current state of the game that is sent to clients after joining a game or after requesting game state.
 * It contains information that can change during the game, such as the current turn, turn pointer, board state, and team info.
 */
public record GameStateValue(
        Game.State gameState,
        List<TeamInfo> teams,
        List<TurnOrderEntry> turnOrder,
        Integer currentTurn,
        Integer turnPointer,
        String[][] board
) {
}
