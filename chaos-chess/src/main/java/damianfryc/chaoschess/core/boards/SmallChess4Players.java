package damianfryc.chaoschess.core.boards;

import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.PieceFactory;
import damianfryc.chaoschess.core.pieces.movesets.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SmallChess4Players implements BoardDefinition {
    @Override
    public int getId() {
        return 33;
    }

    @Override
    public String getName() {
        return "Small Chess 4 players";
    }

    @Override
    public String getDescription() {
        return "All normal chess pieces but in smaller setup for 4 players.";
    }

    @Override
    public boolean testOnly() {
        return false;
    }

    @Override
    public int getRequiredTeams() {
        return 4;
    }

    @Override
    public int getWidth() {
        return 9;
    }

    @Override
    public int getHeight() {
        return 9;
    }

    @Override
    public Board create() {
        Board board = new Board(getId(), getWidth(), getHeight());
        PieceFactory pieceFactory = new PieceFactory(board);

        // Team 0
        List<Piece> pieces = pieceFactory.createRectangleOfPieces(
                new int[]{0, 4},
                new int[]{1, 1},
                List.of(new PawnMovement())
        );

        pieces.add(pieceFactory.createPiece(new int[]{0, 0}, List.of(new RookMoveset())));
        pieces.add(pieceFactory.createPiece(new int[]{1, 0}, List.of(new KnightMoveset())));
        pieces.add(pieceFactory.createPiece(new int[]{2, 0}, List.of(new QueenMoveset())));
        pieces.add(pieceFactory.createPiece(new int[]{3, 0}, List.of(new KingMoveset())));
        pieces.add(pieceFactory.createPiece(new int[]{4, 0}, List.of(new BishopMoveset())));


        // Team 1 mirrored
        pieceFactory.setTeamId(1);
        List<Piece> secondTeamPieces = pieceFactory.mirrorCenter(pieces);


        // Team 2
        pieceFactory.setTeamId(2);
        List<Piece> thirdTeamPieces = pieceFactory.createRectangleOfPieces(
                new int[]{1, 1},
                new int[]{4, 8},
                List.of(new PawnMovement())
        );

        thirdTeamPieces.add(pieceFactory.createPiece(new int[]{0, 8}, List.of(new RookMoveset())));
        thirdTeamPieces.add(pieceFactory.createPiece(new int[]{0, 7}, List.of(new KnightMoveset())));
        thirdTeamPieces.add(pieceFactory.createPiece(new int[]{0, 6}, List.of(new QueenMoveset())));
        thirdTeamPieces.add(pieceFactory.createPiece(new int[]{0, 5}, List.of(new KingMoveset())));
        thirdTeamPieces.add(pieceFactory.createPiece(new int[]{0, 4}, List.of(new BishopMoveset())));


        // Team 3 mirrored
        pieceFactory.setTeamId(3);
        List<Piece> forthTeamPieces = pieceFactory.mirrorCenter(thirdTeamPieces);

        pieces.addAll(secondTeamPieces);
        pieces.addAll(thirdTeamPieces);
        pieces.addAll(forthTeamPieces);
        board.setPieces(pieces);
        return board;
    }
}