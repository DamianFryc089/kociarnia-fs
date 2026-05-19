package damianfryc.dailycat.featured_cat.repositories;

import damianfryc.dailycat.featured_cat.models.CatLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CatLikeRepository extends JpaRepository<CatLike, Long> {

    Optional<CatLike> findCatLikeByFeaturedCatImage_IdAndUser_Id(Long featuredCatImageId, Long userId);
}
