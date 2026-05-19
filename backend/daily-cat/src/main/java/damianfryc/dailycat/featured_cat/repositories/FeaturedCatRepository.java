package damianfryc.dailycat.featured_cat.repositories;

import damianfryc.dailycat.featured_cat.models.FeaturedCatImage;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeaturedCatRepository extends JpaRepository<FeaturedCatImage, Long> {

    @Query("SELECT f FROM FeaturedCatImage f ORDER BY f.featureDate DESC LIMIT :count")
    List<FeaturedCatImage> findCurrentFeaturedCats(@Param("count") int count);


    @Modifying
    @Transactional
    @Query("update FeaturedCatImage f set f.views = f.views + 1 where f.id in :ids")
    void incrementViews(@Param("ids") List<Long> ids);

    boolean existsByCatImage_Id(String id);
}
