package damianfryc.chaoschess.server.lobbies.controllers;

import damianfryc.chaoschess.server.lobbies.dto.AvailableBoardsData;
import damianfryc.chaoschess.server.lobbies.dto.CreateLobbyResponse;
import damianfryc.chaoschess.server.lobbies.dto.LobbyBriefResponse;
import damianfryc.chaoschess.server.lobbies.services.LobbyService;
import damianfryc.core.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@Tag(name = "Chaos Chess", description = "Endpoints related to players in Chaos Chess")
@RequestMapping("/lobbies")
@AllArgsConstructor
public class LobbyController {
    private final LobbyService lobbyService;
    private final SecurityUtils securityUtils;


    // -------------------- GET --------------------

    @GetMapping()
    @Operation(summary = "Get the list of all lobbies with brief info. Admins see all lobbies, regular users see only non-private lobbies and lobbies they are part of")
    public ResponseEntity<List<LobbyBriefResponse>> getLobbies() {

        boolean isAdmin = securityUtils.hasRole("ADMIN");
        List<LobbyBriefResponse> lobbies = lobbyService.getLobbiesInfoBrief(isAdmin);
        return ResponseEntity.ok(lobbies);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get brief info about a lobby by its id. Admins can access all lobbies, regular users can access only non-private lobbies and lobbies they are part of")
    public ResponseEntity<LobbyBriefResponse> getLobbyById(@PathVariable int id) {
        LobbyBriefResponse lobby = lobbyService.getLobbyInfoBrief(id);
        return ResponseEntity.ok(lobby);
    }

    @GetMapping("/boards")
    @Operation(summary = "Get the list of available chess boards. Admins see all boards, regular users see only non-hidden boards")
    public ResponseEntity<List<AvailableBoardsData>> getAvailableBoards() {
        boolean isAdmin = securityUtils.hasRole("ADMIN");
        return ResponseEntity.ok(lobbyService.getAvailableBoards(isAdmin));
    }

    // -------------------- POST --------------------

    @PostMapping()
    @Operation(summary = "Create a new lobby. Only authenticated users can create lobbies")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CreateLobbyResponse> createLobby() {

        Long creatorId = securityUtils.getCurrentUserId().orElseThrow(
                () -> new RuntimeException("No authenticated user id found while authenticated"));
        String creatorName = securityUtils.getCurrentUsername().orElseThrow(
                () -> new RuntimeException("No authenticated username found while authenticated"));

        CreateLobbyResponse createGameResponse = lobbyService.createLobby(creatorId, creatorName + "'s Lobby");
        return ResponseEntity.ok(createGameResponse);
    }
}
