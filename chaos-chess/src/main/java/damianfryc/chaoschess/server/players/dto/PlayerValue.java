package damianfryc.chaoschess.server.players.dto;

public record PlayerValue(
        Long id,
        String name,
        Integer wins,
        Integer losses,
        Integer draws,
        Integer gamesPlayed,
        String description
) {
}
