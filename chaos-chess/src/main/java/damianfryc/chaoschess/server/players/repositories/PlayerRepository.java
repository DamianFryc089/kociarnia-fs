package damianfryc.chaoschess.server.players.repositories;

import damianfryc.chaoschess.server.players.models.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {
    long countByIdIn(List<Long> ids);

    Optional<Player> findByUserId(Long userId);
}
