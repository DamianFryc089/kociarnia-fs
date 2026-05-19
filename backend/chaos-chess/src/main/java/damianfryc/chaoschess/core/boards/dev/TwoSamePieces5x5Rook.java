package damianfryc.chaoschess.core.boards.dev;

import damianfryc.chaoschess.core.pieces.movesets.RookMoveset;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TwoSamePieces5x5Rook extends TwoSamePieces5x5 {

    public TwoSamePieces5x5Rook() {
        this.pieceMoveset = List.of(new RookMoveset());
    }

    @Override
    public int getId() {
        return 11;
    }
}
