package damianfryc.dailycat.featured_cat.controllers;

import damianfryc.core.security.SecurityUtils;
import damianfryc.dailycat.featured_cat.dto.FeatureCatImageResponse;
import damianfryc.dailycat.featured_cat.dto.FeaturedCatLikeReport;
import damianfryc.dailycat.featured_cat.services.FeaturedCatScheduler;
import damianfryc.dailycat.featured_cat.services.FeaturedCatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@Tag(name = "Daily Cat", description = "Endpoints related to daily cat images management")
@AllArgsConstructor
@RequestMapping("/daily-cat/featured")
public class FeaturedCatController {
    private final FeaturedCatService featuredCatService;
    private final FeaturedCatScheduler featuredCatScheduler;
    private final SecurityUtils securityUtils;

    // -------------------- GET --------------------

    @GetMapping()
    @Operation(summary = "Get the list of last featured cat images information")
    public ResponseEntity<List<FeatureCatImageResponse>> getLastFeaturedCats(@RequestParam(defaultValue = "1") int amount) {
        return ResponseEntity.ok(featuredCatService.getLastFeaturedCatIds(amount));
    }

    @GetMapping("/{id}/likes-reports")
    @Operation(summary = "Get the info if the user liked or reported the featured cat image")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FeaturedCatLikeReport> getLikeAndReportForFeaturedCat(@PathVariable Long id) {
        Long userId = currentUserIdOrThrow();
        return ResponseEntity.ok(featuredCatService.getLikeAndReportForFeaturedCat(userId, id));
    }

    @GetMapping("/favorites")
    @Operation(summary = "Get the list of user's favorite featured cat images information")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<FeatureCatImageResponse>> getFavoriteCats() {
        Long userId = currentUserIdOrThrow();
        return ResponseEntity.ok(featuredCatService.getFavoriteFeaturedCats(userId));
    }


    // -------------------- POST --------------------

    @PostMapping("/like/{id}")
    @Operation(summary = "Like the current featured cat image")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FeatureCatImageResponse> likeFeaturedCat(@PathVariable Long id) {
        Long userId = currentUserIdOrThrow();
        return ResponseEntity.ok(featuredCatService.likeCurrentFeaturedCat(id, userId));
    }


    @PostMapping("/report/{id}")
    @Operation(summary = "Report the current featured cat image")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FeatureCatImageResponse> reportFeaturedCat(@PathVariable Long id) {
        Long userId = currentUserIdOrThrow();
        return ResponseEntity.ok(featuredCatService.reportFeaturedCat(id, userId));
    }

    @PostMapping("/skip")
    @Operation(summary = "Skip the current featured cat image and get the next one")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeatureCatImageResponse> skipFeaturedCat() {
        featuredCatScheduler.scheduleNewFeaturedCat();
        List<FeatureCatImageResponse> lastFeaturedCats = featuredCatService.getLastFeaturedCatIds(1);
        return ResponseEntity.ok(lastFeaturedCats.getFirst());
    }

    // -------------------- DELETE --------------------

    @DeleteMapping("/like/{id}")
    @Operation(summary = "Dislike the current featured cat image")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FeatureCatImageResponse> dislikeFeaturedCat(@PathVariable Long id) {
        Long userId = currentUserIdOrThrow();
        return ResponseEntity.ok(featuredCatService.dislikeFeaturedCat(id, userId));
    }

    @DeleteMapping("/report/{id}")
    @Operation(summary = "Remove report for the current featured cat image")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FeatureCatImageResponse> removeReportFeaturedCat(@PathVariable Long id) {
        Long userId = currentUserIdOrThrow();
        return ResponseEntity.ok(featuredCatService.removeReportFeaturedCat(id, userId));
    }


    private Long currentUserIdOrThrow() {
        // #TODO: alter securityUtils to throw exception automatically.
        return securityUtils.getCurrentUserId().orElseThrow(
                () -> new RuntimeException("No authenticated user id found while authenticated"));
    }
}