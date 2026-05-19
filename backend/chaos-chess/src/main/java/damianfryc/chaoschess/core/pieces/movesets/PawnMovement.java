package damianfryc.chaoschess.core.pieces.movesets;

import damianfryc.chaoschess.core.handlers.PromotionHandler;
import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.models.StateChange;
import damianfryc.chaoschess.core.models.enums.ChangeType;
import damianfryc.chaoschess.core.pieces.Piece;

import java.util.List;

public class PawnMovement implements PieceMoveset {
    public static final String TYPE = "Pawn";
    private final int maxFirstMoveDistance;

    public PawnMovement() {
        this(2);
    }

    public PawnMovement(int maxFirstMoveDistance) {
        this.maxFirstMoveDistance = Math.max(1, maxFirstMoveDistance);
    }


    @Override
    public boolean canMoveTo(Piece piece, int[] target) {
        Board board = piece.getBoard();
        int[] rel = piece.getRelative(target);
        int[] relRot = piece.teamRotateRelative(rel);


        if (relRot[0] == 0) {
            if (relRot[1] == 1) return true;
            if (relRot[1] > 1 && relRot[1] <= maxFirstMoveDistance && piece.getMoveCount() == 0) {
                int[] currentPos = piece.getPosition();
                for (int step = 1; step < relRot[1]; step++) {
                    int[] pathPos = piece.teamUnrotate(new int[]{piece.teamRotate(currentPos)[0], piece.teamRotate(currentPos)[1] + step});
                    Piece pieceOnPath = board.getPieceAtPosition(pathPos);
                    if (pieceOnPath != null) {
                        return false;
                    }
                }
                piece.resetSpecialCounter();
                return true;
            }
        }

        // En passant
        if (Math.abs(relRot[0]) == 1 && relRot[1] == 1) {
            int[] targetRot = piece.teamRotate(target);
            int[] enemyPosRot = new int[]{targetRot[0], targetRot[1] - relRot[1]};
            int[] enemyPos = piece.teamUnrotate(enemyPosRot);
            Piece enemy = board.getPieceAtPosition(enemyPos);

            return enemy != null
                    && enemy.getTeamId() != piece.getTeamId()
                    && enemy.getPieceMovesets().getFirst() instanceof PawnMovement
                    && enemy.getSpecialCounter() == 1
                    && enemy.getMoveCount() == 1;
        }
        return false;
    }

    @Override
    public boolean canCaptureAt(Piece piece, int[] target) {
        int[] rel = piece.getRelative(target);
        int[] relRot = piece.teamRotateRelative(rel);
        return Math.abs(relRot[0]) == 1 && relRot[1] == 1;
    }

    @Override
    public void executeSpecial(Piece piece, int[] target, List<StateChange> changes) {
        Board board = piece.getBoard();
        int[] rel = piece.getRelative(target);
        int[] relRot = piece.teamRotateRelative(rel);

        if (Math.abs(relRot[0]) == 1 && relRot[1] == 1) {
            int[] targetRot = piece.teamRotate(target);
            int[] enemyPosRot = new int[]{targetRot[0], targetRot[1] - relRot[1]};
            int[] enemyPos = piece.teamUnrotate(enemyPosRot);
            Piece enemy = board.getPieceAtPosition(enemyPos);

            if (enemy != null
                    && enemy.getTeamId() != piece.getTeamId()
                    && enemy.getPieceMovesets().getFirst() instanceof PawnMovement
                    && enemy.getSpecialCounter() == 1
                    && enemy.getMoveCount() == 1) {
                enemy.destroy(piece, changes);
            }
        }

        int[] boardSizes = piece.getBoardSizesRotated();
        int[] relPos = piece.teamRotate(target);
        if (relPos[1] == boardSizes[1] - 1) {
            List<String> possiblePromotions = List.of(
                    QueenMoveset.TYPE,
                    RookMoveset.TYPE,
                    BishopMoveset.TYPE,
                    KnightMoveset.TYPE
            );

            PromotionHandler promHandler = piece.getPromotionHandler();
            String promotionType = promHandler.getNextPromotion();

            if (possiblePromotions.contains(promotionType)) {
                changes.add(new StateChange(ChangeType.PROMOTION, target, piece.getType(), promotionType, piece.getId()));
                List<PieceMoveset> newMovesets = promHandler.getMovesets(promotionType);
                piece.setPieceMovesets(newMovesets);
                return;
            }

            String possiblePromotionsString = promHandler.toPossiblePromotionString(possiblePromotions);
            changes.add(new StateChange(ChangeType.NEED_PROMOTION, target, possiblePromotionsString, piece.getId()));
        }

    }


    @Override
    public String getType() {
        return TYPE;
    }
}
