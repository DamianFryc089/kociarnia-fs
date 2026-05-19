package damianfryc.core.auth;

import damianfryc.core.auth.dto.AuthResponse;
import damianfryc.core.auth.models.LoginResult;
import damianfryc.core.users.models.UserDeviceInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.Duration;

@Slf4j
@RestController
@Tag(name = "Core", description = "Core api endpoints for Kociarnia")
@RequestMapping("/auth")
public class GoogleAuthController {

    private final GoogleAuthService googleAuthService;
    private final long refreshExpiration;

    GoogleAuthController(
            @Value("${jwt.refreshExpiration}") long refreshExpiration,
            GoogleAuthService googleAuthService
    ) {
        this.refreshExpiration = refreshExpiration;
        this.googleAuthService = googleAuthService;
    }


    // -------------------- GET --------------------

    @GetMapping("/google/start")
    @Operation(summary = "Start Google OAuth2 flow by redirecting to Google's authorization endpoint")
    public ResponseEntity<Void> startGoogleAuth(HttpServletRequest request) {
        if (!googleAuthService.isEnabled()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }

        GoogleAuthService.GoogleAuthorizationRequest authorizationRequest =
                googleAuthService.prepareAuthorizationRequest();

        ResponseCookie stateCookie = ResponseCookie.from(GoogleAuthService.STATE_COOKIE_NAME, authorizationRequest.state())
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path("/api/auth/google")
                .maxAge(GoogleAuthService.STATE_COOKIE_TTL_SECONDS)
                .build();

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(authorizationRequest.authorizationUrl()))
                .header("Set-Cookie", stateCookie.toString())
                .build();
    }

    @GetMapping("/google/callback")
    @Operation(summary = "Handle Google OAuth2 callback, exchange code for tokens, and redirect to frontend")
    public ResponseEntity<Void> handleGoogleCallback(
            @RequestParam String code,
            @RequestParam String state,
            HttpServletRequest request,
            @CookieValue(value = GoogleAuthService.STATE_COOKIE_NAME, required = false) String stateCookie
    ) {
        if (!googleAuthService.isEnabled()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }

        String frontendRedirectUrl = googleAuthService.handleCallback(code, state, stateCookie);
        ResponseCookie clearStateCookie = ResponseCookie.from(GoogleAuthService.STATE_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path("/api/auth/google")
                .maxAge(0)
                .build();

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(frontendRedirectUrl))
                .header("Set-Cookie", clearStateCookie.toString())
                .build();
    }

    // -------------------- POST --------------------

    @PostMapping("/google/exchange")
    @Operation(summary = "Exchange Google OAuth2 code for access and refresh tokens, set refresh token cookie")
    public ResponseEntity<AuthResponse> exchangeGoogleCode(@RequestParam String exchangeCode, HttpServletRequest httpRequest) {
        UserDeviceInfo deviceInfo = AuthController.getDeviceInfo(httpRequest);

        LoginResult loginResult = googleAuthService.exchangeCodeForAuth(exchangeCode, deviceInfo);
        ResponseCookie cookie = AuthController.buildRefreshTokenCookie(loginResult.refreshToken(),
                Duration.ofMillis(refreshExpiration).minus(Duration.ofMinutes(5)));
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(AuthResponse.fromLoginResult(loginResult));
    }
}
