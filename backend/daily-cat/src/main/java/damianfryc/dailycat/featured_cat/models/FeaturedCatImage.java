package damianfryc.dailycat.featured_cat.models;

import damianfryc.dailycat.cat_images.models.CatImage;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@NoArgsConstructor
@Table(name = "featured_cat_images")
public class FeaturedCatImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cat_image_id", nullable = false)
    private CatImage catImage;

    @Column(name = "feature_date", nullable = false)
    private LocalDateTime featureDate;

    private long likes = 0;
    private long reports = 0;
    private long views = 0;

}
