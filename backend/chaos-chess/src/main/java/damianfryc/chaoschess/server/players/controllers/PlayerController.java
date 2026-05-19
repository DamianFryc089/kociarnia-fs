package damianfryc.chaoschess.server.players.controllers;

import damianfryc.chaoschess.server.players.dto.OnlineCountValue;
import damianfryc.chaoschess.server.players.dto.PlayerRequest;
import damianfryc.chaoschess.server.players.dto.PlayerValue;
import damianfryc.chaoschess.server.players.services.OnlinePresenceService;
import damianfryc.chaoschess.server.players.services.PlayerService;
import damianfryc.core.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@Tag(name = "Chaos Chess", description = "Endpoints related to players in Chaos Chess")
@RequestMapping("/players")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;
    private final OnlinePresenceService onlinePresenceService;
    private final SecurityUtils securityUtils;

    // -------------------- GET --------------------

    @GetMapping("/online-count")
    @Operation(summary = "Get the number of currently online players")
    public ResponseEntity<OnlineCountValue> getOnlineCount() {
        return ResponseEntity.ok(new OnlineCountValue(onlinePresenceService.getOnlineCount()));
    }

    @GetMapping("/me")
    @Operation(summary = "Get info about the currently authenticated player")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PlayerValue> getCurrentPlayerInfo() {
        Long playerId = securityUtils.getCurrentUserId().orElseThrow(
                () -> new RuntimeException("No authenticated user found while authenticated"));
        PlayerValue playerValue = playerService.getPlayerInfo(playerId);
        return ResponseEntity.ok(playerValue);
    }

    // -------------------- POST --------------------

    @PostMapping("/info")
    @Operation(summary = "Get info about players by their ids")
    public ResponseEntity<List<PlayerValue>> getPlayersByIds(@RequestBody @Valid PlayerRequest request) {
        List<PlayerValue> players = playerService.getPlayersInfo(request);
        return ResponseEntity.ok(players);
    }


}
