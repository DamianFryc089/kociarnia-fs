package damianfryc.dailycat.featured_cat.services;

import damianfryc.dailycat.cat_images.models.CatImage;
import damianfryc.dailycat.cat_images.services.CatImageService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class FeaturedCatScheduler {
    private final FeaturedCatService featuredCatService;
    private final CatImageService catImageService;

    //    @Scheduled(fixedRate = 120 * 1000) // Runs every 2 minutes for testing purposes
    @Scheduled(cron = "0 0 0 * * ?") // Runs every day at midnight
    public void scheduleNewFeaturedCat() {
        List<CatImage> randomCatImages = catImageService.getXRandomApprovedImages(50);
        if (randomCatImages.isEmpty()) {
            log.warn("No cat images available to feature");
            return;
        }

        CatImage catImageToFeature = randomCatImages.getFirst();
        for (CatImage catImage : randomCatImages) {
            if (!featuredCatService.isCatImageFeatured(catImage)) {
                catImageToFeature = catImage;
                break;
            }
        }
        featuredCatService.featureNewCatImage(catImageToFeature);
        log.info("Featured new cat image with id: {}", catImageToFeature.getId());
    }
}
