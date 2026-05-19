package damianfryc.dailycat.cat_images.models;

import damianfryc.core.filestorage.FileInfo;
import damianfryc.dailycat.daily_cat_user.models.DailyCatUser;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "cat_images")
public class CatImage {

    @Id
    private String id;

    private String originalName;
    private String contentType;
    private long size;
    private long thumbnailSize;
    private Boolean approved;

    @ManyToOne
    @JoinColumn(name = "uploader_id")
    private DailyCatUser uploader;

    private LocalDateTime uploadDate;


    public String getThumbnailId() {
        return id + "_thumb";
    }

    /**
     * The file info used for retrieving the original image from storage.
     */
    public FileInfo toFileInfo(String bucketName) {
        return new FileInfo(bucketName, id, contentType, size);
    }

    /**
     * The thumbnail info used for retrieving the thumbnail from storage.
     */
    public FileInfo toThumbnailFileInfo(String bucketName, String thumbnailContentType) {
        return new FileInfo(bucketName, getThumbnailId(), thumbnailContentType, thumbnailSize);
    }
}
