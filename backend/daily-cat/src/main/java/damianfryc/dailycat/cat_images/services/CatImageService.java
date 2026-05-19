package damianfryc.dailycat.cat_images.services;

import damianfryc.core.exceptions.ResourceNotFoundException;
import damianfryc.core.filestorage.FileInfo;
import damianfryc.core.filestorage.services.FileStorageService;
import damianfryc.dailycat.cat_images.dto.CatImageInfo;
import damianfryc.dailycat.cat_images.dto.CatImageStreamData;
import damianfryc.dailycat.cat_images.models.CatImage;
import damianfryc.dailycat.cat_images.repositories.CatImageRepository;
import damianfryc.dailycat.daily_cat_user.models.DailyCatUser;
import damianfryc.dailycat.daily_cat_user.services.DailyCatUserService;
import damianfryc.dailycat.utils.ImageUtils;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CatImageService {
    public static final String THUMBNAIL_CONTENT_TYPE = "image/jpeg";

    // #TODO: Move bucket names to configuration
    private static final String CAT_IMAGE_BUCKET = "cat-images";
    private static final String CAT_TO_APPROVE_IMAGE_BUCKET = "cat-images-to-approve";
    private final CatImageRepository catImageRepository;
    private final FileStorageService fileStorageService;
    private final DailyCatUserService dailyCatUserService;

    CatImageService(CatImageRepository catImageRepository, FileStorageService fileStorageService,
                    DailyCatUserService dailyCatUserService) throws IOException {
        this.catImageRepository = catImageRepository;
        this.fileStorageService = fileStorageService;
        this.dailyCatUserService = dailyCatUserService;
        fileStorageService.ensureBucketExists(CAT_IMAGE_BUCKET);
        fileStorageService.ensureBucketExists(CAT_TO_APPROVE_IMAGE_BUCKET);
    }

    /**
     * Saves the uploaded cat image to storage and creates a CatImage entity in the database.
     *
     * @param image      the uploaded image file
     * @param uploaderId the ID of the user uploading the image
     * @return a CatImageInfo object containing metadata about the saved cat image
     * @throws IOException if there is an error processing the image file
     */
    @Transactional(rollbackOn = Exception.class)
    public CatImageInfo saveImage(MultipartFile image, long uploaderId) throws IOException {
        DailyCatUser uploader = dailyCatUserService.getOrCreateUser(uploaderId);

        // Validate file type and content
        String contentType = image.getContentType();
        byte[] fileBytes = image.getBytes();
        if (contentType == null || !contentType.startsWith("image/") || !ImageUtils.isImage(fileBytes)) {
            throw new IllegalArgumentException("File must be an image");
        }

        // Strip metadata to protect user privacy
        String extension = contentType.split("/")[1];
        byte[] strippedImage = ImageUtils.stripMetadata(fileBytes, extension);

        // Create CatImage entity with metadata
        CatImage catImage = CatImage.builder()
                .id(generateUniqueId())
                .originalName(image.getOriginalFilename())
                .contentType(contentType)
                .size(strippedImage.length)
                .uploadDate(LocalDateTime.now())
                .uploader(uploader)
                .approved(false)
                .build();

        // Save the image
        FileInfo fileInfo = new FileInfo(CAT_TO_APPROVE_IMAGE_BUCKET, catImage.getId(), catImage.getContentType(), catImage.getSize());
        fileStorageService.saveFile(fileInfo, strippedImage);

        // Save image metadata to database
        catImageRepository.save(catImage);

        return new CatImageInfo(catImage.getId(), catImage.getContentType(), catImage.getSize(), catImage.getApproved());
    }

    /**
     * Retrieves the cat image file as an InputStream for approval, along with its metadata.
     * The image is retrieved from the "to approve" bucket in storage.
     *
     * @param id the ID of the cat image
     * @return a CatImageStreamData object containing the image stream and metadata
     * @throws IOException if there is an error retrieving the file from storage
     */
    public CatImageStreamData getImageStream(String id, boolean forApproval) throws IOException {
        // Retrieve image metadata from database
        CatImage catImage = getImage(id);

        // Retrieve image file from storage
        FileInfo fileInfo = catImage.toFileInfo(forApproval ? CAT_TO_APPROVE_IMAGE_BUCKET : CAT_IMAGE_BUCKET);
        InputStream imageStream = fileStorageService.getFile(fileInfo);

        // Construct a unique filename for the response
        String imageName = catImage.getId() + "." + catImage.getContentType().split("/")[1];
        return new CatImageStreamData(imageName, catImage.getContentType(), catImage.getSize(), imageStream);
    }

    /**
     * Retrieves information about a cat image by its ID.
     *
     * @param id the ID of the cat image
     * @return a CatImageInfo object containing metadata about the cat image
     */
    public CatImageInfo getImageInfo(String id) {
        CatImage catImage = getImage(id);
        return new CatImageInfo(catImage.getId(), catImage.getContentType(), catImage.getSize(), catImage.getApproved());
    }

    /**
     * Retrieves information about all cat images in the database.
     *
     * @return a list of CatImageInfo for all cat images
     */
    public List<CatImageInfo> getAllImagesInfo() {
        return catImageRepository.findAll().stream()
                .map(img -> new CatImageInfo(img.getId(), img.getContentType(), img.getSize(), img.getApproved()))
                .toList();
    }

    /**
     * Deletes the cat image and its thumbnail from storage and removes the metadata from the database.
     *
     * @param id the ID of the cat image to delete
     */
    public void deleteImage(String id) throws IOException {
        // Retrieve image metadata from database
        CatImage catImage = getImage(id);

        // Delete image file from storage
        FileInfo fileInfo = catImage.toFileInfo(CAT_IMAGE_BUCKET);
        fileStorageService.deleteFile(fileInfo);

        // Delete thumbnail file from storage
        FileInfo thumbnailInfo = catImage.toThumbnailFileInfo(CAT_IMAGE_BUCKET, THUMBNAIL_CONTENT_TYPE);
        fileStorageService.deleteFile(thumbnailInfo);

        // Delete metadata from database
        catImageRepository.delete(catImage);
    }

    /**
     * Retrieves a specified number of random approved cat images.
     *
     * @param count the number of random approved images to retrieve
     * @return a list of CatImage entities that are approved
     */
    public List<CatImage> getXRandomApprovedImages(int count) {
        return catImageRepository.findRandomApprovedImages(count);
    }

    /**
     * Retrieves information about all cat images that are waiting for approval.
     *
     * @return a list of CatImageInfo for images that are not yet approved
     */
    public List<CatImageInfo> getImagesToApproveInfo() {
        return catImageRepository.findAllByApproved(false)
                .stream()
                .map(img -> new CatImageInfo(img.getId(), img.getContentType(), img.getSize(), img.getApproved()))
                .toList();
    }

    /**
     * Approves the image by copying it from the "to approve" bucket to the main PUBLIC bucket and creating a thumbnail.
     *
     * @param id the ID of the image to approve
     * @return the updated CatImageInfo with approved=true
     */
    @Transactional(rollbackOn = Exception.class)
    public CatImageInfo approveImage(String id) throws IOException {
        CatImage catImage = getImage(id);
        if (catImage.getApproved()) {
            throw new IllegalStateException("Image with id " + id + " is already approved");
        }
        catImage.setApproved(true);

        // Copy the image from the "to approve" bucket to the main PUBLIC bucket
        FileInfo toApproveFileInfo = catImage.toFileInfo(CAT_TO_APPROVE_IMAGE_BUCKET);
        FileInfo approvedFileInfo = catImage.toFileInfo(CAT_IMAGE_BUCKET);
        fileStorageService.copyFile(toApproveFileInfo, approvedFileInfo);

        // Create and save thumbnail
        InputStream imageStream = fileStorageService.getFile(toApproveFileInfo);
        byte[] thumbnail = ImageUtils.createThumbnail(imageStream);
        catImage.setThumbnailSize(thumbnail.length);
        FileInfo thumbnailInfo = catImage.toThumbnailFileInfo(CAT_IMAGE_BUCKET, THUMBNAIL_CONTENT_TYPE);
        fileStorageService.saveFile(thumbnailInfo, thumbnail);

        // Update the image metadata in the database
        catImageRepository.save(catImage);
        return new CatImageInfo(catImage.getId(), catImage.getContentType(), catImage.getSize(), catImage.getApproved());
    }

    /**
     * Removes the image from public storage and deletes the thumbnail, keeps the image in the "to approve" bucket.
     *
     * @param id the ID of the image to reject
     * @return the updated CatImageInfo with approved=false
     */
    @Transactional(rollbackOn = Exception.class)
    public CatImageInfo rejectImage(String id) throws IOException {
        // #TODO: Already featured images can be downloaded but not shown from the storage. Fix this.
        CatImage catImage = getImage(id);
        if (!catImage.getApproved()) {
            throw new IllegalStateException("Image with id " + id + " is already rejected");
        }
        catImage.setApproved(false);

        FileInfo toRejectFileInfo = catImage.toFileInfo(CAT_IMAGE_BUCKET);
        fileStorageService.deleteFile(toRejectFileInfo);

        FileInfo thumbnailInfo = catImage.toThumbnailFileInfo(CAT_IMAGE_BUCKET, THUMBNAIL_CONTENT_TYPE);
        fileStorageService.deleteFile(thumbnailInfo);

        catImageRepository.save(catImage);
        return new CatImageInfo(catImage.getId(), catImage.getContentType(), catImage.getSize(), catImage.getApproved());
    }

    /**
     * Helper method to retrieve a CatImage entity by its ID. It throws a ResourceNotFoundException if the image does not exist.
     *
     * @param id the ID of the cat image
     * @return the CatImage entity
     */
    private CatImage getImage(String id) {
        return catImageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cat image not found with id: " + id));
    }

    /**
     * Generates a unique ID for a new cat image. It ensures that the generated ID does not already exist in the database.
     *
     * @return a unique ID string
     */
    private String generateUniqueId() {
        String randomId;
        do {
            randomId = UUID.randomUUID().toString();
        } while (catImageRepository.existsById(randomId));
        return randomId;
    }
}
