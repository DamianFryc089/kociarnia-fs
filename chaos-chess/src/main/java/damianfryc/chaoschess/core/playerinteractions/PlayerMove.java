package damianfryc.chaoschess.core.playerinteractions;

import java.util.Arrays;

public record PlayerMove(int[] from, int[] to) {
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlayerMove that = (PlayerMove) o;
        return Arrays.equals(from, that.from) && Arrays.equals(to, that.to);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(from);
        result = 31 * result + Arrays.hashCode(to);
        return result;
    }
}
