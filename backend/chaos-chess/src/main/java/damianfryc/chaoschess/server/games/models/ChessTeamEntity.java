package damianfryc.chaoschess.server.games.models;

import damianfryc.chaoschess.core.models.Team;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ChessTeamEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Integer teamIndex;

    @Enumerated(EnumType.STRING)
    private Team.Status status;

    @ElementCollection
    @CollectionTable(name = "chess_team_players", joinColumns = @JoinColumn(name = "team_id"))
    @Column(name = "player_id")
    private List<Long> players;

    @Column(nullable = false)
    private long remainingTimeMillis = -1L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private ChessGameEntity gameEntity;
}
