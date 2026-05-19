package damianfryc.dailycat.cat_images.repositories;

import damianfryc.dailycat.cat_images.models.CatImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CatImageRepository extends JpaRepository<CatImage, String> {
    @Query(value = "SELECT * FROM cat_images WHERE approved = TRUE ORDER BY RANDOM() LIMIT :count", nativeQuery = true)
    List<CatImage> findRandomApprovedImages(int count);

    List<CatImage> findAllByApproved(Boolean approved);
}
