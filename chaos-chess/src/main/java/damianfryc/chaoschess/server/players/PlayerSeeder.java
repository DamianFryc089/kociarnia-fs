package damianfryc.chaoschess.server.players;

import damianfryc.chaoschess.server.players.models.Player;
import damianfryc.chaoschess.server.players.repositories.PlayerRepository;
import damianfryc.core.users.models.User;
import damianfryc.core.users.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class PlayerSeeder implements CommandLineRunner {

    private final PlayerRepository playerRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (playerRepository.count() == 0) {
            List<User> users = userRepository.findAll();

            List<Player> players = users.stream()
                .map(user -> Player.builder()
                        .user(user)
                        .build())
                .toList();

            playerRepository.saveAll(players);
            log.info("Players seeded successfully.");
        }
    }
}