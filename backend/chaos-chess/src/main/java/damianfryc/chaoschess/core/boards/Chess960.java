package damianfryc.chaoschess.core.boards;

import damianfryc.chaoschess.core.models.Board;
import damianfryc.chaoschess.core.pieces.Piece;
import damianfryc.chaoschess.core.pieces.PieceFactory;
import damianfryc.chaoschess.core.pieces.movesets.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class Chess960 implements BoardDefinition {
    private static final int POSITION_COUNT = 960;
    private static final int RANDOM_SEED = 0;
    private static final int[] DARK_SQUARE_FILES = {0, 2, 4, 6};
    private static final int[] LIGHT_SQUARE_FILES = {1, 3, 5, 7};
    private static final int[][] KNIGHT_COMBINATIONS = {
            {0, 1}, {0, 2}, {0, 3}, {0, 4}, {1, 2},
            {1, 3}, {1, 4}, {2, 3}, {2, 4}, {3, 4}
    };

    @Override
    public int getId() {
        return 3;
    }

    @Override
    public String getName() {
        return "Chess960";
    }

    @Override
    public String getDescription() {
        return "Fischer Random chess. The pieces on the back rank are randomized with the only constraints being that the bishops must be on opposite colors and the king must be between the rooks";
    }

    @Override
    public boolean testOnly() {
        return false;
    }

    @Override
    public boolean supportsSeed() {
        return true;
    }

    @Override
    public int getMaxSeed() {
        return POSITION_COUNT;
    }

    @Override
    public Board create() {
        return create(RANDOM_SEED);
    }

    @Override
    public Board create(int seed) {
        int normalizedSeed = seed == RANDOM_SEED
                ? ThreadLocalRandom.current().nextInt(POSITION_COUNT)
                : Math.floorMod(seed - 1, POSITION_COUNT);
        Board board = new Board(getId(), normalizedSeed + 1, getWidth(), getHeight());
        PieceFactory pieceFactory = new PieceFactory(board);

        List<Piece> pieces = pieceFactory.createRectangleOfPieces(
                new int[]{0, 7},
                new int[]{1, 1},
                List.of(new PawnMovement())
        );

        List<PieceMoveset> backRank = createBackRank(normalizedSeed);
        for (int x = 0; x < backRank.size(); x++) {
            pieces.add(pieceFactory.createPiece(new int[]{x, 0}, List.of(backRank.get(x))));
        }

        pieceFactory.setTeamId(1);
        List<Piece> blackPawns = pieceFactory.createRectangleOfPieces(
                new int[]{0, 7},
                new int[]{6, 6},
                List.of(new PawnMovement())
        );
        pieces.addAll(blackPawns);

        for (int x = 0; x < backRank.size(); x++) {
            pieces.add(pieceFactory.createPiece(new int[]{x, 7}, List.of(backRank.get(x))));
        }

        board.setPieces(pieces);
        return board;
    }

    private List<PieceMoveset> createBackRank(int seed) {
        PieceMoveset[] backRank = new PieceMoveset[8];
        int index = seed;

        backRank[DARK_SQUARE_FILES[index % DARK_SQUARE_FILES.length]] = new BishopMoveset();
        index /= DARK_SQUARE_FILES.length;

        backRank[LIGHT_SQUARE_FILES[index % LIGHT_SQUARE_FILES.length]] = new BishopMoveset();
        index /= LIGHT_SQUARE_FILES.length;

        List<Integer> emptyFiles = getEmptyFiles(backRank);
        backRank[emptyFiles.get(index % emptyFiles.size())] = new QueenMoveset();
        index /= emptyFiles.size();

        emptyFiles = getEmptyFiles(backRank);
        int[] knights = KNIGHT_COMBINATIONS[index % KNIGHT_COMBINATIONS.length];
        backRank[emptyFiles.get(knights[0])] = new KnightMoveset();
        backRank[emptyFiles.get(knights[1])] = new KnightMoveset();

        emptyFiles = getEmptyFiles(backRank);
        backRank[emptyFiles.get(0)] = new RookMoveset();
        backRank[emptyFiles.get(1)] = new KingMoveset();
        backRank[emptyFiles.get(2)] = new RookMoveset();

        return Arrays.asList(backRank);
    }

    private List<Integer> getEmptyFiles(PieceMoveset[] backRank) {
        List<Integer> emptyFiles = new ArrayList<>();
        for (int i = 0; i < backRank.length; i++) {
            if (backRank[i] == null) {
                emptyFiles.add(i);
            }
        }
        return emptyFiles;
    }
}
