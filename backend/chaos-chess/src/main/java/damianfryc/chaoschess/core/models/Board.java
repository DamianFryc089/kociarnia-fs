package damianfryc.chaoschess.core.models;


import damianfryc.chaoschess.core.pieces.Piece;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class Board {
    @Getter
    private final int id;
    @Getter
    private final int seed;
    @Getter
    private final int width;
    @Getter
    private final int height;
    private final Piece[][] grid;

    private final Map<Integer, Piece> pieces = new HashMap<>();

    public Board(int id, int width, int height) {
        this(id, 0, width, height);
    }

    public Board(int id, int seed, int width, int height) {
        this.id = id;
        this.seed = seed;
        this.width = width;
        this.height = height;
        this.grid = new Piece[width][height];
    }

    public void setPieces(List<Piece> pieces) {
        for (Piece piece : pieces) {
            setPiece(piece.getPosition(), piece);
        }
        pieces.forEach(piece -> this.pieces.put(piece.getId(), piece));
    }

    // used only from Board or Piece class
    public void setPiece(int[] position, Piece piece) {
        if (position == null) return;

        Piece possibleOccupant = getPieceAtPosition(position);
        if (possibleOccupant != null) {
            possibleOccupant.setPosition(null);
            log.error("Deleting occupant");
        }
        grid[position[0]][position[1]] = piece;
    }

    // used only from Board or Piece class
    public void removePiece(int[] position) {
        if (position == null) return;

        Piece possibleEmpty = getPieceAtPosition(position);
        if (possibleEmpty == null) {
            log.error("Skipping empty");
            return;
        }
        grid[position[0]][position[1]] = null;
    }


    public Piece getPieceAtPosition(int[] position) {
        if (isPositionNotOnBoard(position)) {
            return null;
        }
        return grid[position[0]][position[1]];
    }

    public boolean isPositionNotOnBoard(int[] position) {
        return position[0] < 0 || position[0] >= grid.length ||
                position[1] < 0 || position[1] >= grid[0].length;
    }

    public Piece getPieceById(int pieceId) {
        return pieces.get(pieceId);
    }

    public List<Piece> getPieces() {
        return pieces.values()
                .stream()
                .filter(piece -> !piece.isDestroyed())
                .toList();
    }

    public List<Piece> getPieces(int teamId) {
        return pieces.values()
                .stream()
                .filter(piece ->
                        !piece.isDestroyed() && piece.getTeamId() == teamId)
                .toList();
    }
}
