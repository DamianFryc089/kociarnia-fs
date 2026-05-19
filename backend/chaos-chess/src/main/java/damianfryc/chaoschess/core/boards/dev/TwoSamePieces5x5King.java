package damianfryc.chaoschess.core.boards.dev;

import damianfryc.chaoschess.core.pieces.movesets.KingMoveset;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TwoSamePieces5x5King extends TwoSamePieces5x5 {

    public TwoSamePieces5x5King() {
        this.pieceMoveset = List.of(new KingMoveset());
    }

    @Override
    public int getId() {
        return 15;
    }
}
