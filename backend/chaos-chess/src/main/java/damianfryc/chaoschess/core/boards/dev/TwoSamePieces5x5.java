package damianfryc.chaoschess.core.boards.dev;

import damianfryc.chaoschess.core.boards.BoardDefinition;
import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.PieceFactory;
import damianfryc.chaoschess.core.pieces.movesets.PieceMoveset;

import java.util.ArrayList;
import java.util.List;

public abstract class TwoSamePieces5x5 implements BoardDefinition {
    protected List<PieceMoveset> pieceMoveset;

    @Override
    public final String getName() {
        return "Two " + pieceMoveset.getFirst().getType() + "s 5x5";
    }

    @Override
    public final String getDescription() {
        return "A 5x5 board with two " + pieceMoveset.getFirst().getType() + "s facing each other.";
    }

    @Override
    public int getWidth() {
        return 5;
    }

    @Override
    public int getHeight() {
        return 5;
    }

    @Override
    public Board create() {
        Board board = new Board(getId(), getWidth(), getHeight());
        PieceFactory pieceFactory = new PieceFactory(board);

        List<Piece> pieces = new ArrayList<>();

        pieces.add(pieceFactory.createPiece(new int[]{2, 0}, pieceMoveset));

        pieceFactory.setTeamId(1);
        List<Piece> secondTeamPieces = pieceFactory.mirrorCenter(pieces);
        pieces.addAll(secondTeamPieces);

        board.setPieces(pieces);
        return board;
    }
}