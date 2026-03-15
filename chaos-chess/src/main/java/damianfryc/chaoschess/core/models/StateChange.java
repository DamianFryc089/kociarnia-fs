package damianfryc.chaoschess.core.models;

import lombok.Getter;
import lombok.Setter;

@Getter
public class StateChange {
    @Setter
    private Integer turn;
    private final ChangeType type;
    private final int[] positionFrom;
    private final int[] positionTo;
    private final String promotionFrom;
    private final String promotionTo;
    private final int pieceId;


    public StateChange(ChangeType type, int[] positionFrom, String promotionFrom, String promotionTo, int pieceId) {
        this(type, positionFrom, null, promotionFrom, promotionTo, pieceId);
    }

    public StateChange(ChangeType type, int[] positionFrom, String promotionTo, int pieceId) {
        this(type, positionFrom, null, null, promotionTo, pieceId);
    }

    public StateChange(ChangeType type, int[] positionFrom, int[] positionTo, int pieceId) {
        this(type, positionFrom, positionTo, null, null, pieceId);
    }

    public StateChange(ChangeType type, int[] positionFrom, int[] positionTo, String promotionFrom, String promotionTo, int pieceId) {
        this.type = type;
        this.positionFrom = positionFrom;
        this.positionTo = positionTo;
        this.promotionFrom = promotionFrom;
        this.promotionTo = promotionTo;
        this.pieceId = pieceId;
    }

}
