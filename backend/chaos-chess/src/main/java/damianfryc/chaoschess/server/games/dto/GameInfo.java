package damianfryc.chaoschess.server.games.dto;

/**
 * This record represents the basic information about a game that is sent to clients when they join a game or request game info.
 * It contains information that does not change during the game.
 */
public record GameInfo(
        String gameName,
        Integer boardId,
        Integer boardSeed
) {
}
