package damianfryc.core.auth;

import damianfryc.core.auth.dto.*;
import damianfryc.core.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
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
}