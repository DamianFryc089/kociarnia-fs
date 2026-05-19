package damianfryc.chaoschess.server.games.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class GameScheduler {

    private final GameService gameService;

    @Scheduled(fixedRate = 100) // every 100 ms
    public void tickGames() {
        int teamsOutOfTime = gameService.tickAllGames();
        if (teamsOutOfTime > 0)
            log.info("Ticked games, teams out of time: {}", teamsOutOfTime);
    }

    @Scheduled(fixedRate = 30 * 1000L) // every 30 seconds
    public void checkArchivedGamesToDelete() {
        int deletedCount = gameService.deleteOldArchivedGames();
        if (deletedCount > 0)
            log.info("Checked archived games to delete, deleted count: {}", deletedCount);
    }

    @Scheduled(fixedRate = 60 * 60 * 1000L) // every hour
    public void checkForceDrawOldGames() {
        int drawnGamesCount = gameService.drawOldGames();
        if (drawnGamesCount > 0)
            log.info("Checked old games to draw, drawn games count: {}", drawnGamesCount);
    }
}

