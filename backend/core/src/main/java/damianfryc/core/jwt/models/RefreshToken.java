package damianfryc.core.jwt.models;

import damianfryc.core.users.models.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Builder
@Table(name = "refresh_tokens")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class RefreshToken {

    @Id
    private String sessionId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String ipAddress;
    private String userAgent;

    private Date createdAt;

    @Column(nullable = false)
    private Date expiryDate;

    @Setter
    private boolean revoked;

}
