package damianfryc.chaoschess.core.models;

public record OfferRequest(Type type, boolean isRejection, Integer teamId) {
    public enum Type {
        DRAW,
        UNDO,
        RESIGN
    }
}
