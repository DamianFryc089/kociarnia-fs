package damianfryc.chaoschess.core.models;

import lombok.Getter;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    private final Set<Long> playersResign;

    @Getter
    private Status status;
    private boolean statusChanged;

    public Team(int id, List<Long> players) {
        this.id = id;
        this.players = players;
        this.playersResign = new HashSet<>();
        this.status = Status.PLAYING;
        this.statusChanged = false;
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
