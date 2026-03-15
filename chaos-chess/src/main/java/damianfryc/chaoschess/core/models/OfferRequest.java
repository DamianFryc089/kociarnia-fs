package damianfryc.chaoschess.core.models;

public record OfferRequest(Type type, boolean isRejection) {
    public enum Type {
        DRAW,
        UNDO,
        RESIGN
    }
}
