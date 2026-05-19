package damianfryc.dailycat.featured_cat.dto;

import java.time.LocalDateTime;

public record FeatureCatImageResponse(
        Long id,
        String imageId,
        Long likeCount,
        Long viewCount,
        LocalDateTime drawDate
) {
}
