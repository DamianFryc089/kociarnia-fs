package damianfryc.core.auth.dto;

import damianfryc.core.auth.models.LoginResult;

public record AuthResponse(
        String accessToken,
        long id,
        String username,
        String role
) {
    public static AuthResponse fromLoginResult(LoginResult loginResult) {
        return new AuthResponse(
                loginResult.accessToken(),
                loginResult.user().getId(),
                loginResult.user().getUsername(),
                loginResult.user().getRole()
        );
    }
}
