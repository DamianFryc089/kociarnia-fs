package damianfryc.chaoschess.core.models;

import damianfryc.chaoschess.core.models.enums.ChangeType;
import lombok.Getter;

@Getter
public class StateChange {
    private Integer turn;
    private final ChangeType type;

    private final int[] positionFrom;
    private final int[] positionTo;
    private final String promotionFrom;
    private final String promotionTo;
    private final int pieceId;

    private final Integer teamId;
    private final Team.Status teamStatusFrom;
    private final Team.Status teamStatusTo;


    public StateChange setTurn(int turn)
    {
        this.turn = turn;
        return this;
    }

    public StateChange(ChangeType type, int[] positionFrom, String promotionFrom, String promotionTo, int pieceId) {
        this(type, positionFrom, null, promotionFrom, promotionTo, pieceId, null, null, null);
    }

    public StateChange(ChangeType type, int[] positionFrom, String promotionTo, int pieceId) {
        this(type, positionFrom, null, null, promotionTo, pieceId, null, null, null);
    }

    public StateChange(ChangeType type, int[] positionFrom, int[] positionTo, int pieceId) {
        this(type, positionFrom, positionTo, null, null, pieceId, null, null, null);
    }

    public StateChange(ChangeType type, int[] positionFrom, int[] positionTo, String promotionFrom, String promotionTo, int pieceId) {
        this(type, positionFrom, positionTo, promotionFrom, promotionTo, pieceId, null, null, null);
    }

    public StateChange(Integer teamId, Team.Status teamStatusFrom, Team.Status teamStatusTo) {
        this(ChangeType.TEAM_STATUS, null, null, null, null, -1, teamId, teamStatusFrom, teamStatusTo);
    }
    public StateChange(Team team, Team.Status newStatus) {
        this(ChangeType.TEAM_STATUS, null, null, null, null, -1, team.getId(), team.getStatus(), newStatus);
    }

    public StateChange(ChangeType type, int[] positionFrom, int[] positionTo, String promotionFrom, String promotionTo, int pieceId,
                       Integer teamId, Team.Status teamStatusFrom, Team.Status teamStatusTo) {
        this.type = type;
        this.positionFrom = positionFrom;
        this.positionTo = positionTo;
        this.promotionFrom = promotionFrom;
        this.promotionTo = promotionTo;
        this.pieceId = pieceId;
        this.teamId = teamId;
        this.teamStatusFrom = teamStatusFrom;
        this.teamStatusTo = teamStatusTo;
    }

}
