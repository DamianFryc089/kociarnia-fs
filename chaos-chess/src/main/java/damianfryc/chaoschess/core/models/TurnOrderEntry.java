package damianfryc.chaoschess.core.models;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public final class TurnOrderEntry {
    public long playerId;
    public final int teamId;
    public boolean playing;

    @Override
    public boolean equals(Object obj) {
        if (obj == null || obj.getClass() != TurnOrderEntry.class) return false;
        return this.playerId == ((TurnOrderEntry) obj).playerId && this.teamId == ((TurnOrderEntry) obj).teamId;
    }
}