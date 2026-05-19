package damianfryc.chaoschess.core;

import damianfryc.chaoschess.core.models.Team;

import java.util.List;

/**
 * Interface exposing operations that helper classes (timer, handlers) may use
 * to interact with the authoritative Game instance without accessing internals directly.
 */
public interface GameContext {
    /**
     * Returns the current game state.
     *
     * @return current game state
     */
    Game.State getState();

    /**
     * Returns the current team id.
     *
     * @return current team id
     */
    int getCurrentTeamId();

    /**
     * Returns list of teams in the game (not snapshot).
     *
     * @return list of teams
     */
    List<Team> getTeams();

    /**
     * Returns the current turn index (starting at 0).
     *
     * @return current turn index
     */
    int getTurn();

    /**
     * Returns list of currently playing player ids (snapshot)
     */
    List<Long> getPlayingPlayers();

    /**
     * Returns list of players for the given team id
     */
    List<Long> getTeamPlayers(int teamId);

    /**
     * Apply a status change for the given team and evaluate end conditions.
     * Returns true if the game moved to OVER as a result.
     */
    boolean applyTeamStatusChange(int teamId, Team.Status newStatus);

    /**
     * Rewind a previously executed turn (undo). undoneTurn is the turn index to revert.
     */
    void rewindTurn(int undoneTurn);

    /**
     * Increment turn counter and advance the turn index.
     */
    void incrementTurnAndAdvance();
}

