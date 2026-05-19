package damianfryc.chaoschess.server.games.controllers;

import damianfryc.chaoschess.server.games.dto.ArchivedGameDataRespond;
import damianfryc.chaoschess.server.games.dto.GameInfo;
import damianfryc.chaoschess.server.games.services.GameArchiverService;
import damianfryc.chaoschess.server.games.services.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Chaos Chess", description = "Endpoints related to players in Chaos Chess")
@RequestMapping("/games")
@AllArgsConstructor
public class ChessGameController {
    private final GameService gameService;
    private final GameArchiverService gameArchiverService;

    // -------------------- GET --------------------

    @GetMapping("/{id}")
    @Operation(summary = "Get brief info about a game by its id")
    public ResponseEntity<GameInfo> getGameInfo(@PathVariable long id) {
        GameInfo gameInfo = gameService.getGameInfo(id);
        return ResponseEntity.ok(gameInfo);
    }

    @GetMapping("/archived/{id}")
    @Operation(summary = "Get archived game data by game id")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ArchivedGameDataRespond> getArchivedGame(@PathVariable long id) {
        ArchivedGameDataRespond archivedGame = gameArchiverService.getArchivedGameData(id);
        return ResponseEntity.ok(archivedGame);

    }
}
