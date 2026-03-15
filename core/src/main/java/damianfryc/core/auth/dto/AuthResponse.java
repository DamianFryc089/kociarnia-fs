package damianfryc.core.auth.dto;

public record AuthResponse(
        String token,
        long id,
        String username,
        String role
) {
}
