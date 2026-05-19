package damianfryc.chaoschess.server.lobbies.services;

import damianfryc.chaoschess.core.boards.BoardDefinition;
import damianfryc.chaoschess.core.boards.BoardFactory;
import damianfryc.chaoschess.server.lobbies.dto.*;
import damianfryc.chaoschess.server.lobbies.mappers.LobbyMapper;
import damianfryc.chaoschess.server.lobbies.models.Lobby;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class LobbyService {
    private static final int MAX_TEAM_TIME_MILLIS = 1000 * 60 * 60 * 24; // 24h
    private final BoardFactory boardFactory;
    private final Map<Integer, Lobby> lobbies = new ConcurrentHashMap<>();
    private int nextLobbyId = 0;

    public LobbyService(BoardFactory boardFactory) {
        this.boardFactory = boardFactory;
    }


    private Lobby getLobby(int lobbyId) {
        Lobby lobby = lobbies.get(lobbyId);
        if (lobby == null) throw new IllegalArgumentException("Lobby not found");
        return lobby;
    }

    public LobbyResponse getLobbyInfo(int lobbyId) throws IllegalArgumentException {
        Lobby lobby = getLobby(lobbyId);
        return LobbyMapper.toDtoDetailed(lobby);
    }

    public LobbyBriefResponse getLobbyInfoBrief(int lobbyId) throws IllegalArgumentException {
        Lobby lobby = getLobby(lobbyId);
        return LobbyMapper.toDtoBrief(lobby);
    }

    public List<LobbyBriefResponse> getLobbiesInfoBrief(boolean privateIncluded) {
        return lobbies.values().stream()
                .filter(lobby -> privateIncluded || !lobby.isPrivate())
                .map(LobbyMapper::toDtoBrief)
                .toList();
    }

    public CreateLobbyResponse createLobby(Long ownerId, String lobbyName) {
        BoardDefinition defaultBoard = BoardFactory.DEFAULT_BOARD;

        List<List<Long>> emptyTeams = IntStream.range(0, defaultBoard.getRequiredTeams())
                .mapToObj(i -> new ArrayList<Long>())
                .collect(Collectors.toList());

        Lobby lobby = Lobby.builder()
                .lobbyId(nextLobbyId)
                .ownerId(ownerId)
                .name(lobbyName)
                .playersInLobby(new HashSet<>())
                .isPrivate(false)
                .boardId(defaultBoard.getId())
                .boardSeed(0)
                .teamTimeMillis(-1L)
                .teams(emptyTeams)
                .build();
        lobbies.put(nextLobbyId, lobby);
        nextLobbyId++;
        return new CreateLobbyResponse(true, lobby.getLobbyId());
    }

    public boolean isHost(Long playerId, int lobbyId) {
        Lobby lobby = getLobby(lobbyId);
        return lobby.getOwnerId() == playerId;
    }

    public void updateLobby(int lobbyId, long playerId, LobbyChangeRequest request) throws IllegalAccessException {
        Lobby lobby = getLobby(lobbyId);
        boolean isHost = lobby.getOwnerId() == playerId;
        if (!lobby.isOpen() && !isHost)
            throw new IllegalAccessException("Lobby is closed. Only the host can make changes.");

        lobby.setBoardId(request.boardId());
        lobby.setBoardSeed(request.boardSeed());

        List<Long> requestedIds = request.teams().stream().flatMap(Collection::stream).toList();
        if (!lobby.getPlayersInLobby().containsAll(requestedIds))
            throw new IllegalArgumentException("One or more players in the teams are not present in this lobby.");
        lobby.setTeams(request.teams());

        if (isHost) {
            lobby.setPrivate(request.isPrivate());
            lobby.setOwnerId(request.ownerId());
            lobby.setOpen(request.isOpen());

            long timeMillis = request.teamTimeMillis() == -1 ? -1 : Math.clamp(request.teamTimeMillis(), 5000, MAX_TEAM_TIME_MILLIS);
            lobby.setTeamTimeMillis(timeMillis);
            String trimmedName = request.name().substring(0, Math.min(50, request.name().length()));
            lobby.setName(trimmedName);
        }
    }

    public boolean lobbyExists(int lobbyId) {
        return lobbies.values().stream().anyMatch(lobby -> lobby.getLobbyId() == lobbyId);
    }

    public void removeLobby(int lobbyId) {
        lobbies.remove(lobbyId);
    }

    public void removePlayerFromLobby(int lobbyId, long playerId) {
        Lobby lobby;
        try {
            lobby = getLobby(lobbyId);
        } catch (Exception ignored) {
            // Lobby could have been removed already
            return;
        }

        lobby.getTeams().forEach(team -> team.removeIf(id -> id == playerId));
        lobby.getPlayersInLobby().remove(playerId);

        if (lobby.getPlayersInLobby().isEmpty()) {
            lobbies.remove(lobbyId);
            return;
        }

        if (playerId == lobby.getOwnerId()) {
            Long nextHost = lobby.getPlayersInLobby().stream().findFirst().get();
            lobby.setOwnerId(nextHost);
        }
    }

    public void addPlayerToLobby(int lobbyId, long playerId) {
        Lobby lobby = getLobby(lobbyId);
        lobby.getPlayersInLobby().add(playerId);
    }

    public List<AvailableBoardsData> getAvailableBoards(boolean includeTest) {
        return boardFactory.getAllDefinitions(includeTest).stream()
                .map(def -> new AvailableBoardsData(
                        def.getId(),
                        def.getName(),
                        def.getDescription(),
                        def.getRequiredTeams(),
                        def.getWidth(),
                        def.getHeight(),
                        def.supportsSeed(),
                        def.getMinSeed(),
                        def.getMaxSeed()
                ))
                .toList();
    }
}
