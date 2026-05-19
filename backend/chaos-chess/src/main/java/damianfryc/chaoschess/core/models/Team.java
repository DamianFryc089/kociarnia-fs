package damianfryc.chaoschess.core.models;

import lombok.Getter;

import java.util.List;

@Getter
public class Team {

    public enum Status {
        PLAYING,
        WON,
        LOST,
        DREW
    }

    @Getter
    private final int id;
    @Getter
    private final List<Long> players;

    @Getter
    private Status status;
    private boolean statusChanged;

    @Getter
    private volatile long remainingTimeMillis = -1;

    public Team(int id, List<Long> players, long initialTimeMillis) {
        this.id = id;
        this.players = players;
        this.status = Status.PLAYING;
        this.statusChanged = false;
        this.remainingTimeMillis = initialTimeMillis;
    }

    public synchronized boolean decrementTime(long deltaMillis) {
        if (remainingTimeMillis == -1) return false;
        remainingTimeMillis -= deltaMillis;
        if (remainingTimeMillis <= 0) {
            remainingTimeMillis = 0;
            return true;
        }
        return false;
    }

    public void setStatus(Status newStatus) {
        if (this.status != newStatus) {
            this.status = newStatus;
            this.statusChanged = true;
        }
    }

    public void clearStatusChange()
    {
        statusChanged = false;
    }
}
