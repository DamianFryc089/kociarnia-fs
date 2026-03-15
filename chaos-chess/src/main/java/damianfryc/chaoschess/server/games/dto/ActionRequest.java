package damianfryc.chaoschess.server.games.dto;

public record ActionRequest(
        int[] moveFrom,
        int[] moveTo,
        String piecePromotion
) {
}
