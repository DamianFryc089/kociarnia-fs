package damianfryc.chaoschess.server.players.mappers;

import damianfryc.chaoschess.server.players.dto.PlayerValue;
import damianfryc.chaoschess.server.players.models.Player;

public class PlayerMapper {
    private PlayerMapper() {}
    public static PlayerValue mapToValue(Player player) {
        return new PlayerValue(
                player.getId(),
                player.getUser().getUsername(),
                player.getWins(),
                player.getLoses(),
                player.getDraws(),
                player.getGamesPlayed(),
                player.getDescription()
        );
    }
}
