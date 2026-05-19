package damianfryc.chaoschess.core.boards.dev;

import damianfryc.chaoschess.core.pieces.movesets.BishopMoveset;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TwoSamePieces5x5Bishop extends TwoSamePieces5x5 {

    public TwoSamePieces5x5Bishop() {
        this.pieceMoveset = List.of(new BishopMoveset());
    }

    @Override
    public int getId() {
        return 13;
    }
}
