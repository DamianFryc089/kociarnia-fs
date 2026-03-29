package damianfryc.chaoschess.core.boards.dev;

import damianfryc.chaoschess.core.pieces.movesets.QueenMoveset;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TwoSamePieces5x5Queen extends TwoSamePieces5x5 {

    public TwoSamePieces5x5Queen() {
        this.pieceMoveset = List.of(new QueenMoveset());
    }

    @Override
    public int getId() {
        return 14;
    }
}
