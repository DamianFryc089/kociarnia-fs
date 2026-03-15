package damianfryc.chaoschess.server.games.repositories;

import damianfryc.chaoschess.server.games.models.ChessGameEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChessGameRepository extends JpaRepository<ChessGameEntity, Long> {}
