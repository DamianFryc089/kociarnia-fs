package damianfryc.chaoschess.core.boards.dev;

import damianfryc.chaoschess.core.boards.BoardDefinition;
import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.PieceFactory;
import damianfryc.chaoschess.core.pieces.movesets.QueenMoveset;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class FFA4Teams implements BoardDefinition {

    @Override
    public int getId() {
        return 25;
    }

    @Override
    public String getName() {
        return "FFA4Teams";
    }

    @Override
    public int getRequiredTeams() {
        return 4;
    }

    @Override
    public Board create() {
        Board board = new Board(getId(),getWidth(), getHeight());
        PieceFactory pieceFactory = new PieceFactory(board);

        List<Piece> pieces = new ArrayList<>();

        pieces.add(pieceFactory.createPiece(new int[]{0, 0}, List.of(new QueenMoveset())));

        pieceFactory.setTeamId(1);
        pieces.add(pieceFactory.createPiece(new int[]{7, 0}, List.of(new QueenMoveset())));

        pieceFactory.setTeamId(2);
        pieces.add(pieceFactory.createPiece(new int[]{7, 7}, List.of(new QueenMoveset())));

        pieceFactory.setTeamId(3);
        pieces.add(pieceFactory.createPiece(new int[]{0, 7}, List.of(new QueenMoveset())));

        board.setPieces(pieces);
        return board;
    }
}
