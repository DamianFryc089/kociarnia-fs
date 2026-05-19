package damianfryc.chaoschess.core.boards;

import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.PieceFactory;
import damianfryc.chaoschess.core.pieces.movesets.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LosAlamosChess implements BoardDefinition {
    @Override
    public int getId() {
        return 2;
    }

    @Override
    public String getName() {
        return "Los Alamos Chess";
    }

    @Override
    public String getDescription() {
        return "6x6 chess without bishops, based on the Los Alamos variant.";
    }

    @Override
    public boolean testOnly() {
        return false;
    }

    @Override
    public int getWidth() {
        return 6;
    }

    @Override
    public int getHeight() {
        return 6;
    }

    @Override
    public Board create() {
        Board board = new Board(getId(), getWidth(), getHeight());
        PieceFactory pieceFactory = new PieceFactory(board);

        List<Piece> pieces = pieceFactory.createRectangleOfPieces(
                new int[]{0, 5},
                new int[]{1, 1},
                List.of(new PawnMovement())
        );

        pieces.add(pieceFactory.createPiece(new int[]{0, 0}, List.of(new RookMoveset())));
        pieces.add(pieceFactory.createPiece(new int[]{1, 0}, List.of(new KnightMoveset())));
        pieces.add(pieceFactory.createPiece(new int[]{2, 0}, List.of(new QueenMoveset())));
        pieces.add(pieceFactory.createPiece(new int[]{3, 0}, List.of(new KingMoveset())));
        pieces.add(pieceFactory.createPiece(new int[]{4, 0}, List.of(new KnightMoveset())));
        pieces.add(pieceFactory.createPiece(new int[]{5, 0}, List.of(new RookMoveset())));

        pieceFactory.setTeamId(1);
        List<Piece> secondTeamPieces = pieceFactory.mirrorCenter(pieces);
        pieces.addAll(secondTeamPieces);

        board.setPieces(pieces);
        return board;
    }
}
