package damianfryc.dailycat.featured_cat.services;

import damianfryc.dailycat.cat_images.models.CatImage;
import damianfryc.dailycat.daily_cat_user.models.DailyCatUser;
import damianfryc.dailycat.daily_cat_user.services.DailyCatUserService;
import damianfryc.dailycat.featured_cat.dto.FeatureCatImageResponse;
import damianfryc.dailycat.featured_cat.dto.FeaturedCatLikeReport;
import damianfryc.dailycat.featured_cat.mappers.FeaturedCatImageMapper;
import damianfryc.dailycat.featured_cat.models.CatLike;
import damianfryc.dailycat.featured_cat.models.CatReport;
import damianfryc.dailycat.featured_cat.models.FeaturedCatImage;
import damianfryc.dailycat.featured_cat.repositories.CatLikeRepository;
import damianfryc.dailycat.featured_cat.repositories.CatReportRepository;
import damianfryc.dailycat.featured_cat.repositories.FeaturedCatRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class FeaturedCatService {
    private final FeaturedCatRepository featuredCatRepository;
    private final DailyCatUserService dailyCatUserService;
    private final CatLikeRepository catLikeRepository;
    private final CatReportRepository catReportRepository;

    private FeaturedCatImage getCatImageById(Long id) {
        return featuredCatRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Featured cat image not found with id: " + id));
    }

    public List<FeatureCatImageResponse> getLastFeaturedCatIds(int amount) {
        List<FeaturedCatImage> featuredCatImages = featuredCatRepository.findCurrentFeaturedCats(amount);
        if (featuredCatImages.isEmpty())
            throw new IllegalStateException("No featured cat images found");

        featuredCatRepository.incrementViews(featuredCatImages.stream().map(FeaturedCatImage::getId).toList());
        return FeaturedCatImageMapper.toDTOs(featuredCatImages);
    }

    @Transactional
    public FeatureCatImageResponse likeCurrentFeaturedCat(Long id, Long userId) {
        List<FeaturedCatImage> featuredCatImages = featuredCatRepository.findCurrentFeaturedCats(1);
        FeaturedCatImage catImage = featuredCatImages.stream()
                .filter(image -> image.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Featured cat image not found with id: " + id));


        DailyCatUser user = dailyCatUserService.getOrCreateUser(userId);
        CatLike catLike = new CatLike();
        catLike.setFeaturedCatImage(catImage);
        catLike.setUser(user);
        catLike.setDate(LocalDateTime.now());
        catLikeRepository.save(catLike);

        catImage.setLikes(catImage.getLikes() + 1);
        featuredCatRepository.save(catImage);
        return FeaturedCatImageMapper.toDTO(catImage);
    }

    @Transactional
    public FeatureCatImageResponse dislikeFeaturedCat(Long id, Long userId) {
        FeaturedCatImage catImage = getCatImageById(id);

        DailyCatUser user = dailyCatUserService.getOrCreateUser(userId);
        CatLike catLike = catLikeRepository.findCatLikeByFeaturedCatImage_IdAndUser_Id(catImage.getId(), user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Like not found for user and featured cat image"));

        catLikeRepository.delete(catLike);
        catImage.setLikes(catImage.getLikes() - 1);
        featuredCatRepository.save(catImage);
        return FeaturedCatImageMapper.toDTO(catImage);
    }

    @Transactional
    public FeatureCatImageResponse reportFeaturedCat(Long id, Long userId) {
        FeaturedCatImage catImage = getCatImageById(id);

        DailyCatUser user = dailyCatUserService.getOrCreateUser(userId);
        CatReport catReport = new CatReport();
        catReport.setFeaturedCatImage(catImage);
        catReport.setUser(user);
        catReport.setDate(LocalDateTime.now());
        catReportRepository.save(catReport);

        catImage.setReports(catImage.getReports() + 1);
        featuredCatRepository.save(catImage);
        return FeaturedCatImageMapper.toDTO(catImage);
    }

    @Transactional
    public FeatureCatImageResponse removeReportFeaturedCat(Long id, Long userId) {
        FeaturedCatImage catImage = getCatImageById(id);

        DailyCatUser user = dailyCatUserService.getOrCreateUser(userId);
        CatReport catReport = catReportRepository.findCatReportByFeaturedCatImage_IdAndUser_Id(catImage.getId(), user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Report not found for user and featured cat image"));
        ;

        catReportRepository.delete(catReport);
        catImage.setReports(catImage.getReports() - 1);
        featuredCatRepository.save(catImage);
        return FeaturedCatImageMapper.toDTO(catImage);
    }

    @Transactional
    public List<FeatureCatImageResponse> getFavoriteFeaturedCats(Long userId) {
        DailyCatUser user = dailyCatUserService.getOrCreateUser(userId);
        List<CatLike> catLikes = user.getLikedCatImages();
        List<Long> featuredCatImageIds = catLikes.stream()
                .map(catLike -> catLike.getFeaturedCatImage().getId())
                .toList();

        List<FeaturedCatImage> featuredCatImages = featuredCatRepository.findAllById(featuredCatImageIds);
        featuredCatRepository.incrementViews(featuredCatImageIds);
        return FeaturedCatImageMapper.toDTOs(featuredCatImages);
    }

    public boolean isCatImageFeatured(CatImage catImage) {
        return featuredCatRepository.existsByCatImage_Id(catImage.getId());
    }

    public void featureNewCatImage(CatImage catImage) {
        FeaturedCatImage featuredCatImage = new FeaturedCatImage();
        featuredCatImage.setCatImage(catImage);
        featuredCatImage.setFeatureDate(LocalDateTime.now());
        featuredCatRepository.save(featuredCatImage);
    }

    public FeaturedCatLikeReport getLikeAndReportForFeaturedCat(Long userId, Long featuredCatImageId) {
        DailyCatUser user = dailyCatUserService.getOrCreateUser(userId);

        FeaturedCatImage featuredCatImage = getCatImageById(featuredCatImageId);

        boolean liked = user.likedFeaturedCatImage(featuredCatImage);
        boolean reported = user.reportedFeaturedCatImage(featuredCatImage);

        return new FeaturedCatLikeReport(liked, reported);
    }
}
