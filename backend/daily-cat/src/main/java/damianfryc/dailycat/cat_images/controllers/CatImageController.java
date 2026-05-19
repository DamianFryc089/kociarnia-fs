package damianfryc.dailycat.cat_images.controllers;

import damianfryc.core.security.SecurityUtils;
import damianfryc.dailycat.cat_images.dto.CatImageInfo;
import damianfryc.dailycat.cat_images.services.CatImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@Tag(name = "Daily Cat", description = "Endpoints related to daily cat images management")
@RequestMapping("/daily-cat/images")
@AllArgsConstructor
public class CatImageController {
    private final CatImageService catImageService;
    private final SecurityUtils securityUtils;

    // -------------------- GET --------------------

    @GetMapping("/{id}/info")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get information about a cat image by its ID")
    public ResponseEntity<CatImageInfo> getCatImageInfo(@PathVariable String id) {
        return ResponseEntity.ok(catImageService.getImageInfo(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get information about all cat images")
    public ResponseEntity<List<CatImageInfo>> getAllCatImagesInfo() {
        return ResponseEntity.ok(catImageService.getAllImagesInfo());
    }

    @GetMapping("/to-approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get information about cat images waiting for approval")
    public ResponseEntity<List<CatImageInfo>> getCatImagesToApproveInfo() {
        return ResponseEntity.ok(catImageService.getImagesToApproveInfo());
    }

    // -------------------- POST --------------------

    @PostMapping("/to-approve/{id}/approve")
    @Operation(summary = "Approve a cat image by its ID")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CatImageInfo> approveCatImage(@PathVariable String id) throws IOException {
        return ResponseEntity.ok(catImageService.approveImage(id));
    }

    @PostMapping("/to-approve/{id}/reject")
    @Operation(summary = "Reject a cat image by its ID")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CatImageInfo> rejectCatImage(@PathVariable String id) throws IOException {
        return ResponseEntity.ok(catImageService.rejectImage(id));
    }

    // -------------------- DELETE --------------------

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a cat image by its ID")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCatImage(@PathVariable String id) throws IOException {
        catImageService.deleteImage(id);
        return ResponseEntity.noContent().build();
    }
}