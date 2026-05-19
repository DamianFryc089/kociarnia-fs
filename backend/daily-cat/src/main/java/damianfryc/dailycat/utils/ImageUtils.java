package damianfryc.dailycat.utils;

import net.coobird.thumbnailator.Thumbnails;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Utility class for image processing tasks such as validating image data and stripping metadata.
 */
public class ImageUtils {
    private ImageUtils() {
        /* This utility class should not be instantiated */
    }


    /**
     * Checks if the provided byte array can be decoded as an image.
     *
     * @param data the byte array to check
     * @return true if the data is a valid image, false otherwise
     */
    public static boolean isImage(byte[] data) {
        try (ByteArrayInputStream in = new ByteArrayInputStream(data)) {
            BufferedImage img = ImageIO.read(in);
            return img != null;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Strips metadata from the given image data while preserving the image content.
     *
     * @param data       the original image data as a byte array
     * @param formatName the format of the image (e.g., "jpeg", "png")
     * @return a byte array containing the image data with metadata stripped
     * @throws IOException if an error occurs during processing
     */
    public static byte[] stripMetadata(byte[] data, String formatName) throws IOException {
        try (ByteArrayInputStream in = new ByteArrayInputStream(data)) {
            BufferedImage img = ImageIO.read(in);
            if (img == null) return data;

            // write to new image to strip metadata, with alpha channel if supported
            BufferedImage out = new BufferedImage(img.getWidth(), img.getHeight(),
                    img.getColorModel().hasAlpha() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
            Graphics2D g = out.createGraphics();
            g.drawImage(img, 0, 0, null);
            g.dispose();

            String format = formatName.equalsIgnoreCase("jpeg") ? "jpg" : formatName;
            try (var outputStream = new ByteArrayOutputStream()) {
                ImageIO.write(out, format, outputStream);
                return outputStream.toByteArray();
            }
        }
    }

    /**
     * Creates a thumbnail of the given image input stream.
     *
     * @param imageInputStream the input stream of the original image
     * @return a byte array containing the thumbnail image data
     * @throws IOException if an error occurs during thumbnail creation
     */
    public static byte[] createThumbnail(InputStream imageInputStream) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Thumbnails.of(imageInputStream)
                    .size(200, 200)
                    .outputFormat("jpg")
                    .toOutputStream(out);
            return out.toByteArray();
        }
    }
}
