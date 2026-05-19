package damianfryc.chaoschess.server.players.models;

import damianfryc.core.users.models.User;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Player {
    @Id
    private Long id;

    @OneToOne
    @MapsId
    private User user;

    @Builder.Default
    private int gamesPlayed = 0;

    @Builder.Default
    private int wins = 0;

    @Builder.Default
    private int loses = 0;

    @Builder.Default
    private int draws = 0;

    @Builder.Default
    private String description = "";

}