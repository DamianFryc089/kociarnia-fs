package damianfryc.dailycat.daily_cat_user.models;

import damianfryc.core.users.models.User;
import damianfryc.dailycat.cat_images.models.CatImage;
import damianfryc.dailycat.featured_cat.models.CatLike;
import damianfryc.dailycat.featured_cat.models.CatReport;
import damianfryc.dailycat.featured_cat.models.FeaturedCatImage;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Builder
@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class DailyCatUser {
    @Id
    private Long id;

    @OneToOne
    @MapsId
    private User user;

    @OneToMany(mappedBy = "uploader", orphanRemoval = true)
    @OrderBy("uploadDate DESC")
    private List<CatImage> uploadedCatImages = new ArrayList<>();

    @OneToMany(mappedBy = "user", orphanRemoval = true)
    @OrderBy("date DESC")
    private List<CatLike> likedCatImages = new ArrayList<>();

    @OneToMany(mappedBy = "user", orphanRemoval = true)
    @OrderBy("date DESC")
    private List<CatReport> reportedCatImages = new ArrayList<>();

    public boolean likedFeaturedCatImage(FeaturedCatImage featuredCatImage) {
        return likedCatImages.stream()
                .anyMatch(like -> like.getFeaturedCatImage().equals(featuredCatImage));
    }

    public boolean reportedFeaturedCatImage(FeaturedCatImage featuredCatImage) {
        return reportedCatImages.stream()
                .anyMatch(report -> report.getFeaturedCatImage().equals(featuredCatImage));
    }
}