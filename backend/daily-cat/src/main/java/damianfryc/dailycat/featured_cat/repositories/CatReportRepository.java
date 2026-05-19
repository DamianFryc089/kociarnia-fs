package damianfryc.dailycat.featured_cat.repositories;

import damianfryc.dailycat.featured_cat.models.CatReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CatReportRepository extends JpaRepository<CatReport, Long> {

    Optional<CatReport> findCatReportByFeaturedCatImage_IdAndUser_Id(Long catImageId, Long userId);
}
