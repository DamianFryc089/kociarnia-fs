package damianfryc.core.auth;

import damianfryc.core.auth.dto.*;
import damianfryc.core.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final GoogleAuthService googleAuthService;
    private final SecurityUtils securityUtils;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        log.info("Login attempt for user: {}", request.username());
        AuthResponse response = authService.login(request);
        log.info("User {} logged in successfully", request.username());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registering new user: {}", request.username());
        RegisterResponse response = authService.register(request);
        log.info("User {} registered successfully", request.username());
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<MeResponse> getCurrentUser() {
        MeResponse currentUser = securityUtils.getCurrentUser()
                .map(user -> new MeResponse(user.getId(), user.getUsername(), user.getEmail()))
                .orElseThrow(() -> new RuntimeException("No authenticated user found"));
        return ResponseEntity.ok(currentUser);
    }

    @GetMapping("/google/start")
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

    @PostMapping("/google/exchange")
    public ResponseEntity<AuthResponse> exchangeGoogleCode(@RequestParam String exchangeCode) {
        return ResponseEntity.ok(googleAuthService.exchangeCodeForAuth(exchangeCode));
    }
}
