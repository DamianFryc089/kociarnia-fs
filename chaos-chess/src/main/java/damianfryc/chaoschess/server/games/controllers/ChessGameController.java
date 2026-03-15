package damianfryc.chaoschess.server.games.controllers;

import damianfryc.chaoschess.server.games.dto.ArchivedGameDataRespond;
import damianfryc.chaoschess.server.games.dto.GameInfo;
import damianfryc.chaoschess.server.games.services.GameService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/games")
public class ChessGameController {
    private final GameService gameService;

    @GetMapping("/{id}")
    public ResponseEntity<GameInfo> checkGame(@PathVariable long id){
        GameInfo gameInfo = gameService.getGameInfo(id);
        return ResponseEntity.ok(gameInfo);
    }

    @GetMapping("/archived/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ArchivedGameDataRespond> getArchivedGame(@PathVariable long id){
        ArchivedGameDataRespond archivedGame = gameService.getArchivedGameData(id);
        return ResponseEntity.ok(archivedGame);

    }
}
