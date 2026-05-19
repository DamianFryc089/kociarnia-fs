package damianfryc.dailycat.featured_cat.mappers;


import damianfryc.dailycat.featured_cat.dto.FeatureCatImageResponse;
import damianfryc.dailycat.featured_cat.models.FeaturedCatImage;

import java.util.List;

public class FeaturedCatImageMapper {
    private FeaturedCatImageMapper() {
        /* This utility class should not be instantiated */
    }

    public static FeatureCatImageResponse toDTO(FeaturedCatImage featuredCatImage) {
        if (featuredCatImage == null) {
            return null;
        }

        return new FeatureCatImageResponse(
                featuredCatImage.getId(),
                featuredCatImage.getCatImage().getId(),
                featuredCatImage.getLikes(),
                featuredCatImage.getViews(),
                featuredCatImage.getFeatureDate()
        );
    }

    public static List<FeatureCatImageResponse> toDTOs(List<FeaturedCatImage> featuredCatImages) {
        if (featuredCatImages == null) {
            return null;
        }
        return featuredCatImages.stream()
                .map(FeaturedCatImageMapper::toDTO)
                .toList();
    }

}
