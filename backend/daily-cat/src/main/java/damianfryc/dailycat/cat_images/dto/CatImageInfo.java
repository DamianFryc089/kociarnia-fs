package damianfryc.dailycat.cat_images.dto;

public record CatImageInfo(
        String id,
        String contentType,
        long size,
        Boolean approved
) {
}
