package damianfryc.core.auth;

import damianfryc.core.auth.dto.*;
import damianfryc.core.auth.models.LoginResult;
import damianfryc.core.exceptions.AuthorizationException;
import damianfryc.core.security.SecurityUtils;
import damianfryc.core.users.models.UserDeviceInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@Slf4j
@RestController
@Tag(name = "Core", description = "Core api endpoints for Kociarnia")
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final SecurityUtils securityUtils;
    private final long refreshExpiration;

    AuthController(
            @Value("${jwt.refreshExpiration}") long refreshExpiration,
            AuthService authService,
            SecurityUtils securityUtils
    ) {
        this.refreshExpiration = refreshExpiration;
        this.authService = authService;
        this.securityUtils = securityUtils;
    }


    // -------------------- GET --------------------

    @Operation(summary = "Get information about the currently authenticated user")
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MeResponse> getCurrentUser() {
        MeResponse currentUser = securityUtils.getCurrentUser()
                .map(user -> new MeResponse(user.getId(), user.getUsername(), user.getEmail()))
                .orElseThrow(() -> new RuntimeException("No authenticated user found"));
        return ResponseEntity.ok(currentUser);
    }

    // -------------------- POST --------------------

    @PostMapping("/login")
    @Operation(summary = "Authenticate user with username and password, return access token and set refresh token cookie")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request, HttpServletRequest httpRequest) {
        log.info("Login attempt for user: {}", request.username());
        UserDeviceInfo deviceInfo = getDeviceInfo(httpRequest);
        LoginResult loginResult = authService.login(request, deviceInfo);

        ResponseCookie cookie = buildRefreshTokenCookie(loginResult.refreshToken(),
                Duration.ofMillis(refreshExpiration).minus(Duration.ofMinutes(5)));

        log.info("User {} logged in successfully", request.username());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(AuthResponse.fromLoginResult(loginResult));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token using refresh token from cookie")
    public ResponseEntity<AuthResponse> refreshToken(HttpServletRequest request) {
        if (request.getCookies() == null) {
            throw new AuthorizationException("No cookies found in request");
        }

        String refreshToken = null;
        for (var cookie : request.getCookies()) {
            if ("refreshToken".equals(cookie.getName())) {
                refreshToken = cookie.getValue();
                break;
            }
        }

        if (refreshToken == null) {
            throw new AuthorizationException("Refresh token cookie not found");
        }

        AuthResponse response = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user with username, email and password")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registering new user: {}", request.username());
        RegisterResponse response = authService.register(request);
        log.info("User {} registered successfully", request.username());
        return ResponseEntity.ok(response);
    }


    @PostMapping("/logout")
    @Operation(summary = "Logout the user by invalidating the refresh token and clearing the cookie")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        if (request.getCookies() != null) {
            String refreshToken = null;
            for (var cookie : request.getCookies()) {
                if ("refreshToken".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                    break;
                }
            }
            if (refreshToken != null) {
                authService.logout(refreshToken);
            }
        }

        ResponseCookie clearCookie = buildRefreshTokenCookie("", Duration.ZERO);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearCookie.toString())
                .build();
    }

    static UserDeviceInfo getDeviceInfo(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        String ipAddress = request.getRemoteAddr();
        return new UserDeviceInfo(userAgent, ipAddress);
    }

    static ResponseCookie buildRefreshTokenCookie(String refreshToken, Duration customMaxAge) {
        return ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(customMaxAge)
                .sameSite("Strict")
                .build();
    }
}
