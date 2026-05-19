package damianfryc.core.auth;

import damianfryc.core.auth.dto.AuthRequest;
import damianfryc.core.auth.dto.AuthResponse;
import damianfryc.core.auth.dto.RegisterRequest;
import damianfryc.core.auth.dto.RegisterResponse;
import damianfryc.core.auth.models.LoginResult;
import damianfryc.core.jwt.JwtService;
import damianfryc.core.jwt.models.RefreshToken;
import damianfryc.core.users.models.User;
import damianfryc.core.users.models.UserDeviceInfo;
import damianfryc.core.users.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResult login(AuthRequest request, UserDeviceInfo deviceInfo) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        Object principal = authentication.getPrincipal();

        String username;
        if (principal instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        } else {
            throw new IllegalStateException(
                    "Unexpected principal type: " + (principal == null ? "null" : principal.getClass().getName())
            );
        }

        User user = userService.findByUsername(username);

        String refreshToken = jwtService.generateRefreshToken(user, deviceInfo);
        String accessToken = jwtService.generateAccessToken(user, user.getRole());
        return new LoginResult(accessToken, refreshToken, user);
    }

    public AuthResponse refreshToken(String refreshToken) throws IllegalArgumentException {
        RefreshToken storedToken = jwtService.getValidRefreshTokenFromString(refreshToken);
        User user = storedToken.getUser();

        String newAccessToken = jwtService.generateAccessToken(user, user.getRole());
        return new AuthResponse(newAccessToken, user.getId(), user.getUsername(), user.getRole());
    }

    public RegisterResponse register(RegisterRequest request) {
        userService.validatePassword(request.password());
        userService.validateUsernameUnique(null, request.username());
        userService.validateEmailUnique(null, request.email());

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole("ROLE_USER");

        userService.save(user);

        return new RegisterResponse(true);
    }

    public void logout(String refreshToken) {
        try {
            RefreshToken tokenEntity = jwtService.getValidRefreshTokenFromString(refreshToken);
            jwtService.revokeRefreshToken(tokenEntity);
        } catch (Exception e) {
            // Token is invalid or already revoked, ignore
        }
    }
}