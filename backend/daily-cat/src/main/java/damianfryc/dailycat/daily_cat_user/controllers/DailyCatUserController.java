package damianfryc.dailycat.daily_cat_user.controllers;

import damianfryc.dailycat.daily_cat_user.dto.DailyCatUserInfo;
import damianfryc.dailycat.daily_cat_user.services.DailyCatUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@Tag(name = "Daily Cat", description = "Endpoints related to daily cat images management")
@RequestMapping("/daily-cat/users")
@RequiredArgsConstructor
public class DailyCatUserController {

    private final DailyCatUserService dailyCatUserService;

    // -------------------- GET --------------------

    @GetMapping("/{id}")
    @Operation(summary = "Get user info related to daily cat features")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DailyCatUserInfo> getDailyCatUser(@PathVariable Long id) {
        DailyCatUserInfo userInfo = dailyCatUserService.getUserInfo(id);
        return ResponseEntity.ok(userInfo);
    }

}
