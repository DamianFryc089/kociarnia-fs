package damianfryc.chaoschess.core.models;

import java.util.List;

public record ActionResult(
        Status status,
        boolean teamStateChanged,
        Long performerId,
        Integer turnPointer,
        String message,
        List<StateChange> changes
) {

    public enum Status {
        MOVE_ACCEPTED,
        PROMOTION_ACCEPTED,
        NEED_PROMOTION,
        MOVE_REJECTED,
        PROMOTION_REJECTED
    }

    public static ActionResult errorResult(String message) {
        return new ActionResult(Status.MOVE_REJECTED, false, null, null, message, null);
    }

    public static ActionResult errorPromotionResult(String message) {
        return new ActionResult(Status.PROMOTION_REJECTED, false, null, null, message, null);
    }
}