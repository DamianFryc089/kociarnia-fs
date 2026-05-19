package damianfryc.chaoschess.core.boards.dev;

import damianfryc.chaoschess.core.boards.BoardDefinition;
import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.PieceFactory;
import damianfryc.chaoschess.core.pieces.movesets.PawnMovement;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Test3x2 implements BoardDefinition {
    @Override
    public int getId() {
        return 26;
    }

    @Override
    public int getHeight() {
        return 3;
    }

    @Override
    public int getWidth() {
        return 2;
    }

    @Override
    public int getRequiredTeams() {
        return 1;
    }

    @Override
    public Board create() {
        Board board = new Board(getId(), getWidth(), getHeight());
        PieceFactory pieceFactory = new PieceFactory(board);

        List<Piece> pieces = new ArrayList<>();
        pieces.add(pieceFactory.createPiece(
                new int[]{0, 0},
                List.of(new PawnMovement())
        ));
        board.setPieces(pieces);
        return board;
    }
}