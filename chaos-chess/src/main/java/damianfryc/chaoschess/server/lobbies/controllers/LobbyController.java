package damianfryc.chaoschess.server.lobbies.controllers;

import damianfryc.chaoschess.server.lobbies.dto.BoardsDataResponse;
import damianfryc.chaoschess.server.lobbies.dto.CreateLobbyResponse;
import damianfryc.chaoschess.server.lobbies.dto.LobbyBriefResponse;
import damianfryc.chaoschess.server.lobbies.services.LobbyService;
import damianfryc.core.security.SecurityUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/lobbies")
public class LobbyController {
    private final LobbyService lobbyService;
    private final SecurityUtils securityUtils;


    @GetMapping()
    public ResponseEntity<List<LobbyBriefResponse>> getLobbies() {

        boolean isAdmin = securityUtils.hasRole("ADMIN");
        List<LobbyBriefResponse> lobbies = lobbyService.getLobbiesInfoBrief(isAdmin);
        return ResponseEntity.ok(lobbies);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LobbyBriefResponse> checkLobby(@PathVariable int id){
        LobbyBriefResponse lobby = lobbyService.getLobbyInfoBrief(id);
        return ResponseEntity.ok(lobby);
    }


    @PreAuthorize("isAuthenticated()")
    @PostMapping()
    public ResponseEntity<CreateLobbyResponse> createLobby() {

        Long creatorId = securityUtils.getCurrentUserId().orElseThrow(
                () -> new RuntimeException("No authenticated user id found while authenticated"));
        String creatorName = securityUtils.getCurrentUsername().orElseThrow(
                () -> new RuntimeException("No authenticated username found while authenticated"));

        CreateLobbyResponse createGameResponse = lobbyService.createLobby(creatorId, creatorName + "'s Lobby");
        return ResponseEntity.ok(createGameResponse);
    }


    @GetMapping("/boards")
    public ResponseEntity<BoardsDataResponse> getAvailableBoards() {
        boolean isAdmin = securityUtils.hasRole("ADMIN");
        return ResponseEntity.ok(lobbyService.getAvailableBoards(isAdmin));
    }
}
