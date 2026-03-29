package damianfryc.chaoschess.core.boards.dev;

import damianfryc.chaoschess.core.pieces.movesets.KnightMoveset;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TwoSamePieces5x5Knight extends TwoSamePieces5x5 {

    public TwoSamePieces5x5Knight() {
        this.pieceMoveset = List.of(new KnightMoveset());
    }

    @Override
    public int getId() {
        return 12;
    }
}
