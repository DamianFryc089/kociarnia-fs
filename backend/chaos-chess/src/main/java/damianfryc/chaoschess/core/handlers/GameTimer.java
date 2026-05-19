package damianfryc.chaoschess.core.handlers;

import damianfryc.chaoschess.core.Game;
import damianfryc.chaoschess.core.GameContext;
import damianfryc.chaoschess.core.models.Team;
import lombok.Getter;

import java.util.List;

public class GameTimer {

    private final GameContext ctx;
    @Getter
    private final long initialTeamTimeMillis;
    private final long startTimeMillis;
    private long lastTimeUpdateMillis;

    public GameTimer(GameContext ctx, long initialTeamTimeMillis) {
        this.ctx = ctx;
        this.initialTeamTimeMillis = initialTeamTimeMillis;
        this.lastTimeUpdateMillis = System.currentTimeMillis();
        this.startTimeMillis = lastTimeUpdateMillis;
    }

    public long getElapsedTimeMillis() {
        return System.currentTimeMillis() - startTimeMillis;
    }

    public Long[] getTimeLeftForTeams() {
        List<Team> teams = ctx.getTeams();
        Long[] timeLeft = new Long[teams.size()];
        for (int i = 0; i < teams.size(); i++)
            timeLeft[i] = teams.get(i).getRemainingTimeMillis();
        return timeLeft;
    }

    /**
     * @return true if the current team's time reached zero and the status change was applied, false otherwise
     */
    public synchronized boolean tick() {
        long now = System.currentTimeMillis();
        if (ctx.getState() != Game.State.RUNNING) {
            lastTimeUpdateMillis = now;
            return false;
        }

        long delta = now - lastTimeUpdateMillis;
        if (delta <= 0) return false;

        int currentTeamId = ctx.getCurrentTeamId();
        Team currentTeam = ctx.getTeams().get(currentTeamId);

        boolean reachedZero = currentTeam.decrementTime(delta);
        lastTimeUpdateMillis = now;

        if (reachedZero) {
            boolean ended = ctx.applyTeamStatusChange(currentTeamId, Team.Status.LOST);
            if (!ended) {
                ctx.incrementTurnAndAdvance();
            }
        }

        return reachedZero;
    }
}

