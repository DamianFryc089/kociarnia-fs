package damianfryc.core.jwt.models;

import java.util.Date;

public record AccessToken(String token, String username, Long userId, String role, Date issuedAt, Date expiresAt) {
}