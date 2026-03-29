package damianfryc.chaoschess.core.boards.dev;

import damianfryc.chaoschess.core.pieces.movesets.GodMoveset;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TwoSamePieces5x5God extends TwoSamePieces5x5 {

    public TwoSamePieces5x5God() {
        this.pieceMoveset = List.of(new GodMoveset());
    }

    @Override
    public int getId() {
        return 16;
    }

}
