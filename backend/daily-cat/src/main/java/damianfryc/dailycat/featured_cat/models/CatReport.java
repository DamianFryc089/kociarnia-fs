package damianfryc.dailycat.featured_cat.models;

import damianfryc.dailycat.daily_cat_user.models.DailyCatUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "cat_reports",
        uniqueConstraints = @UniqueConstraint(columnNames = {"featured_cat_image_id", "user_id"}))
public class CatReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "featured_cat_image_id", nullable = false)
    private FeaturedCatImage featuredCatImage;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private DailyCatUser user;

    private LocalDateTime date;
}
