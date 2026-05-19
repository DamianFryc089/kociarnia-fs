package damianfryc.core.auth.models;

import damianfryc.core.users.models.User;

public record LoginResult(
        String accessToken,
        String refreshToken,
        User user
) {
}
