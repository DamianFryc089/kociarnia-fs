package damianfryc.chaoschess.core.boards;

import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.PieceFactory;
import damianfryc.chaoschess.core.pieces.movesets.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DoubleChess implements BoardDefinition {
    private static final int[][] BACK_RANK = {
            {0, 0}, {1, 0}, {2, 0}, {3, 0}, {4, 0}, {5, 0}, {6, 0}, {7, 0},
            {8, 0}, {9, 0}, {10, 0}, {11, 0}, {12, 0}, {13, 0}, {14, 0}, {15, 0}
    };

    @Override
    public int getId() {
        return 4;
    }

    @Override
    public String getName() {
        return "Double Chess";
    }

    @Override
    public String getDescription() {
        return "Two side-by-side orthodox armies on a 16x12 board. Pawns may advance up to four squares on their first move.";
    }

    @Override
    public boolean testOnly() {
        return false;
    }

    @Override
    public int getWidth() {
        return 16;
    }

    @Override
    public int getHeight() {
        return 12;
    }

    @Override
    public Board create() {
        Board board = new Board(getId(), getWidth(), getHeight());
        PieceFactory pieceFactory = new PieceFactory(board);

        List<Piece> pieces = pieceFactory.createRectangleOfPieces(
                new int[]{0, 15},
                new int[]{1, 1},
                List.of(new PawnMovement(4))
        );

        pieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        BACK_RANK[0], BACK_RANK[7],
                        BACK_RANK[8], BACK_RANK[15]
                },
                List.of(new RookMoveset())
        ));

        pieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        BACK_RANK[1], BACK_RANK[6],
                        BACK_RANK[9], BACK_RANK[14]
                },
                List.of(new KnightMoveset())
        ));

        pieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        BACK_RANK[2], BACK_RANK[5],
                        BACK_RANK[10], BACK_RANK[13]
                },
                List.of(new BishopMoveset())
        ));

        pieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        BACK_RANK[3], BACK_RANK[11]
                },
                List.of(new QueenMoveset())
        ));

        pieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        BACK_RANK[4], BACK_RANK[12]
                },
                List.of(new KingMoveset())
        ));

        pieceFactory.setTeamId(1);
        List<Piece> secondTeamPieces = pieceFactory.createRectangleOfPieces(
                new int[]{0, 15},
                new int[]{10, 10},
                List.of(new PawnMovement(4))
        );

        secondTeamPieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        new int[]{0, 11}, new int[]{7, 11},
                        new int[]{8, 11}, new int[]{15, 11}
                },
                List.of(new RookMoveset())
        ));

        secondTeamPieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        new int[]{1, 11}, new int[]{6, 11},
                        new int[]{9, 11}, new int[]{14, 11}
                },
                List.of(new KnightMoveset())
        ));

        secondTeamPieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        new int[]{2, 11}, new int[]{5, 11},
                        new int[]{10, 11}, new int[]{13, 11}
                },
                List.of(new BishopMoveset())
        ));

        secondTeamPieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        new int[]{3, 11}, new int[]{11, 11}
                },
                List.of(new QueenMoveset())
        ));

        secondTeamPieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        new int[]{4, 11}, new int[]{12, 11}
                },
                List.of(new KingMoveset())
        ));
        pieces.addAll(secondTeamPieces);

        board.setPieces(pieces);
        return board;
    }
}
