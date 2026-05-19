package damianfryc.chaoschess.server.players.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PlayerRequest(
        @NotNull
        List<Integer> ids
) {
}
