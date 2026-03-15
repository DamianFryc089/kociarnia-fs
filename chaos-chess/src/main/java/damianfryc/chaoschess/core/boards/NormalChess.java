package damianfryc.chaoschess.core.boards;

import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.PieceFactory;
import damianfryc.chaoschess.core.pieces.movesets.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NormalChess implements BoardDefinition {
    @Override
    public int getId() {
        return 1;
    }

    @Override
    public String getName() {
        return "Normal Chess";
    }

    @Override
    public String getDescription() {
        return "The classic chess setup with all standard pieces.";
    }

    @Override
    public boolean testOnly() {
        return false;
    }

    @Override
    public Board create() {
        Board board = new Board(getId(), getWidth(), getHeight());
        PieceFactory pieceFactory = new PieceFactory(board);

        List<Piece> pieces = pieceFactory.createRectangleOfPieces(
                new int[]{0, 7},
                new int[]{1, 1},
                List.of(new PawnMovement())
        );

        // Rooks
        pieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        new int[]{0, 0},
                        new int[]{7, 0}
                },
                List.of(new RookMoveset())
        ));

        // Horses
        pieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        new int[]{1, 0},
                        new int[]{6, 0}
                },
                List.of(new KnightMoveset())
        ));

        // Bishops
        pieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        new int[]{2, 0},
                        new int[]{5, 0}
                },
                List.of(new BishopMoveset())
        ));

        // Queen
        pieces.add(pieceFactory.createPiece(
                new int[]{3, 0},
                List.of(new QueenMoveset())
        ));

        // King
        pieces.add(pieceFactory.createPiece(
                new int[]{4, 0},
                List.of(new KingMoveset())
        ));


        // Team 2 mirrored
        pieceFactory.setTeamId(1);

        List<Piece> secondTeamPieces = pieceFactory.createRectangleOfPieces(
                new int[]{0, 7},
                new int[]{6, 6},
                List.of(new PawnMovement())
        );

        // Rooks
        secondTeamPieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        new int[]{0, 7},
                        new int[]{7, 7}
                },
                List.of(new RookMoveset())
        ));

        // Horses
        secondTeamPieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        new int[]{1, 7},
                        new int[]{6, 7}
                },
                List.of(new KnightMoveset())
        ));

        // Bishops
        secondTeamPieces.addAll(pieceFactory.createPieces(
                new int[][]{
                        new int[]{2, 7},
                        new int[]{5, 7}
                },
                List.of(new BishopMoveset())
        ));

        // Queen
        secondTeamPieces.add(pieceFactory.createPiece(
                new int[]{3, 7},
                List.of(new QueenMoveset())
        ));

        // King
        secondTeamPieces.add(pieceFactory.createPiece(
                new int[]{4, 7},
                List.of(new KingMoveset())
        ));


//        List<Piece> secondTeamPieces = pieceFactory.mirrorCenter(pieces);
        pieces.addAll(secondTeamPieces);

        board.setPieces(pieces);
        return board;
    }
}