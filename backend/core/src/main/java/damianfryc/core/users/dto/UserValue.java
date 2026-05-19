package damianfryc.core.users.dto;

public record UserValue(
        Long id,
        String username,
        String email,
        String role
) {
}
