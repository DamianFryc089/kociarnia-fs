package damianfryc.chaoschess.core.pieces;

import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.pieces.movesets.PieceMoveset;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public class PieceFactory {

    private final Board board;

    @Setter
    private int teamId = 0;
    private int nextPieceId = 0;

    public PieceFactory(Board board) {
        this.board = board;
    }


    public Piece createPiece(int[] position, List<PieceMoveset> pieceMoveset) {
        Piece piece = new Piece(board, position, nextPieceId, teamId);
        piece.setPieceMovesets(pieceMoveset);
        nextPieceId++;
        return piece;
    }

    public List<Piece> createRectangleOfPieces(int[] xRange, int[] yRange, List<PieceMoveset> pieceMoveset) {
        List<Piece> newPieces = new ArrayList<>();
        for (int x = xRange[0]; x <= xRange[1]; x++) {
            for (int y = yRange[0]; y <= yRange[1]; y++) {
                newPieces.add(
                        createPiece(new int[]{x, y}, pieceMoveset)
                );
            }
        }
        return newPieces;
    }

    public List<Piece> createPieces(int[][] positions, List<PieceMoveset> pieceMoveset) {
        List<Piece> newPieces = new ArrayList<>();
        for (int[] position : positions) {
            newPieces.add(
                    createPiece(position, pieceMoveset)
            );
        }
        return newPieces;
    }


    public List<Piece> mirrorCenter(List<Piece> pieces) {
        List<Piece> newPieces = new ArrayList<>();
        int width = board.getWidth();
        int height = board.getHeight();

        for (Piece piece : pieces) {
            int[] pos = piece.getPosition();
            int mirroredX = width - 1 - pos[0];
            int mirroredY = height - 1 - pos[1];
            if (mirroredX != pos[0] || mirroredY != pos[1]) {
                Piece mirroredPiece = createPiece(
                        new int[]{mirroredX, mirroredY}, piece.getPieceMovesets()
                );
                newPieces.add(mirroredPiece);
            }
        }
        return newPieces;
    }
}
