package damianfryc.core.auth.dto;

public record MeResponse(
        long id,
        String username,
        String email
) {
}
