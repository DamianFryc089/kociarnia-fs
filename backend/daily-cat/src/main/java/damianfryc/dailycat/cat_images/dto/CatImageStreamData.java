package damianfryc.dailycat.cat_images.dto;

import java.io.InputStream;

public record CatImageStreamData(
        String imageName,
        String contentType,
        long size,
        InputStream imageStream
) {
}
