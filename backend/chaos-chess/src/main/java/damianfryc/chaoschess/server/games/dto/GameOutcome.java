package damianfryc.chaoschess.server.games.dto;

import java.util.List;

public record GameOutcome(
        List<Integer> teamsLostThisTurn,
        List<Integer> teamsWon,
        List<Integer> teamsDrew,
        boolean gameFinished,
        Long[] timeLeftForTeams
) {}
