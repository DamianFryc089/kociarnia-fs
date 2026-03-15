package damianfryc.chaoschess.core.models;

import damianfryc.chaoschess.core.pieces.movesets.*;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;

public class PromotionHandler {
    @AllArgsConstructor
    private static class PromotionEntry {
        public Long playerId;
        public String promotionPieceType;
    }

    private final List<PromotionEntry> promotionList = new ArrayList<>();
    private int promotionIterator = 0;

    public int[] lastPlayerFrom;
    public int[] lastPlayerTo;
    public int lastNeedPromotionIndex = -1;

    public Long getRequiredPromotionPlayerId() {
        return promotionList.getLast().playerId;
    }

    public void clearPromotions() {
        promotionList.clear();
        promotionIterator = 0;
        lastPlayerFrom = null;
        lastPlayerTo = null;
        lastNeedPromotionIndex = -1;
    }

    public void addPlayerToPromote(Long playerId) {
        promotionList.add(new PromotionEntry(playerId, ""));
        promotionIterator = 0;
    }

    public void addPlayerPromotionPiece(String pieceType) {
        promotionList.getLast().promotionPieceType = pieceType;
    }

    public boolean movesPresent() {
        return lastPlayerFrom != null && lastPlayerTo != null;
    }

    public String getNextPromotion() {
        if (promotionList.size() <= promotionIterator) return "";
        return promotionList.get(promotionIterator++).promotionPieceType;
    }

    public List<PieceMoveset> getMovesets(String pieceType) {
        return List.of(switch (pieceType) {
            case QueenMoveset.TYPE -> new QueenMoveset();
            case KingMoveset.TYPE -> new KingMoveset();
            case BishopMoveset.TYPE -> new BishopMoveset();
            case RookMoveset.TYPE -> new RookMoveset();
            case KnightMoveset.TYPE -> new KnightMoveset();
            case GodMoveset.TYPE -> new GodMoveset();
            case PawnMovement.TYPE -> new PawnMovement();
            default -> throw new RuntimeException("Bad promotion piece type");
        });
    }

    public String toPossiblePromotionString(List<String> pieceTypes) {
        StringBuilder sb = new StringBuilder(pieceTypes.getFirst());
        for (int i = 1; i < pieceTypes.size(); i++)
            sb.append("+").append(pieceTypes.get(i));
        return sb.toString();
    }

}
