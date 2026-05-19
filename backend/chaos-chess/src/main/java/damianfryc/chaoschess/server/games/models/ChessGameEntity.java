package damianfryc.chaoschess.server.games.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Entity
@Setter
@Getter
@NoArgsConstructor
public class ChessGameEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    private Instant startedAt;
    private Instant finishedAt;
    private Integer boardId;
    private Integer boardSeed = 0;

    @Column(nullable = false)
    private long teamTimeMillis = -1L;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "state_changes_id")
    private GameStateChangesEntity stateChanges = null;

    @ElementCollection
    @CollectionTable(name = "chess_game_turn_order", joinColumns = @JoinColumn(name = "game_id"))
    @OrderColumn(name = "turn_order")
    private List<TurnOrderEntryEntry> turnOrderEntity;

    @OneToMany(mappedBy = "gameEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChessTeamEntity> teamsEntity;

}
