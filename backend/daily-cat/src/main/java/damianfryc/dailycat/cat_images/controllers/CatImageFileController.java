package damianfryc.dailycat.cat_images.controllers;

import damianfryc.core.filestorage.services.FileStorageService;
import damianfryc.core.filestorage.services.LocalFileStorageService;
import damianfryc.core.security.SecurityUtils;
import damianfryc.dailycat.cat_images.dto.CatImageInfo;
import damianfryc.dailycat.cat_images.dto.CatImageStreamData;
import damianfryc.dailycat.cat_images.services.CatImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Controller responsible for serving cat images stored in local file system.
 */
@Slf4j
@RestController
@RequestMapping("/daily-cat/images/files")
@Tag(name = "Daily Cat", description = "Endpoints related to daily cat images management")
@AllArgsConstructor
public class CatImageFileController {
    private final CatImageService catImageService;
    private final FileStorageService fileStorageService;
    private final SecurityUtils securityUtils;

    // -------------------- GET --------------------

    @GetMapping(path = "/{fileId}")
    @ApiResponse(responseCode = "200", description = "Image retrieved successfully",
            content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE))
    @Operation(summary = "Serve the cat image file by its ID")
    @ConditionalOnBean(LocalFileStorageService.class)
    public ResponseEntity<InputStreamResource> serveCatImage(@PathVariable String fileId) throws IOException {
        CatImageStreamData imageStream = catImageService.getImageStream(fileId, false);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(imageStream.contentType()))
                .contentLength(imageStream.size())
                .header("Content-Disposition", "inline; filename=\"" + imageStream.imageName() + "\"")
                .cacheControl(CacheControl.maxAge(31, TimeUnit.DAYS).cachePublic())
                .body(new InputStreamResource(imageStream.imageStream()));
    }


    @GetMapping("/to-approve/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get the cat image file by its ID for approval")
    @ApiResponse(responseCode = "200", description = "Image retrieved successfully",
            content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE))
    public ResponseEntity<Resource> returnCatImageToApprove(@PathVariable String id) throws IOException {
        CatImageStreamData imageStream = catImageService.getImageStream(id, true);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(imageStream.contentType()))
                .contentLength(imageStream.size())
                .header("Content-Disposition", "inline; filename=\"" + imageStream.imageName() + "\"")
                .body(new InputStreamResource(imageStream.imageStream()));
    }

    // -------------------- POST --------------------

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a new cat image")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CatImageInfo> saveCatImage(
            @Parameter(description = "The cat image file to upload", required = true,
                    content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE))
            @RequestParam("cat-image") MultipartFile catImage) throws IOException {
        Long userId = securityUtils.getCurrentUserId().orElseThrow(
                () -> new IllegalStateException("User must be authenticated to upload cat images"));
        return ResponseEntity.ok(catImageService.saveImage(catImage, userId));
    }
}

