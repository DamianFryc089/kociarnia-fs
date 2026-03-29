package damianfryc.chaoschess.core.boards.dev;

import damianfryc.chaoschess.core.pieces.movesets.PawnMovement;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TwoSamePieces5x5Pawn extends TwoSamePieces5x5 {

    public TwoSamePieces5x5Pawn() {
        this.pieceMoveset = List.of(new PawnMovement());
    }

    @Override
    public int getId() {
        return 10;
    }
}
