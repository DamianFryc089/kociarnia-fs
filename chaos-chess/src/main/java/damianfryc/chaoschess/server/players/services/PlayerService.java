package damianfryc.chaoschess.server.players.services;

import damianfryc.chaoschess.server.players.dto.PlayerRequest;
import damianfryc.chaoschess.server.players.dto.PlayerValue;
import damianfryc.chaoschess.server.players.mappers.PlayerMapper;
import damianfryc.chaoschess.server.players.models.Player;
import damianfryc.chaoschess.server.players.repositories.PlayerRepository;
import damianfryc.core.users.models.User;
import damianfryc.core.users.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class PlayerService {
    private final PlayerRepository playerRepository;
    private final UserRepository userRepository;

    public Player getOrCreatePlayer(Long userId) {
        return playerRepository.findById(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException("User not found"));

                    Player newPlayer = Player.builder()
                            .user(user)
                            .build();

                    return playerRepository.save(newPlayer);
                });
    }

    public Player getPlayerById(long id) {
        return playerRepository.findById(id).orElseThrow(() -> new RuntimeException("Player not found"));
    }

    public boolean existsAllById(List<Long> allPlayerIds) {
        long count = playerRepository.countByIdIn(allPlayerIds);
        return count == allPlayerIds.stream().distinct().count();
    }

    public PlayerValue getPlayerInfo(Long playerId) {
        Player player = getOrCreatePlayer(playerId);
        return PlayerMapper.mapToValue(player);
    }

    public List<PlayerValue> getPlayersInfo(PlayerRequest playerRequest) {
        if (playerRequest.ids().isEmpty()) {
            throw new IllegalArgumentException("No Ids in request body");
        }
        List<Long> longIds = playerRequest.ids().stream()
                .map(Integer::longValue)
                .distinct()
                .toList();

        List<Player> players = playerRepository.findAllById(longIds);

        return players.stream()
                .map(PlayerMapper::mapToValue)
                .toList();
    }
}
