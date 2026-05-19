package damianfryc.core.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import damianfryc.core.auth.dto.AuthResponse;
import damianfryc.core.auth.models.LoginResult;
import damianfryc.core.jwt.JwtService;
import damianfryc.core.users.models.User;
import damianfryc.core.users.models.UserDeviceInfo;
import damianfryc.core.users.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GoogleAuthService {

    public static final String STATE_COOKIE_NAME = "oauth_google_state";
    public static final long STATE_COOKIE_TTL_SECONDS = 300;
    public static final long EXCHANGE_CODE_TTL_MILLIS = 60_000;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final String GOOGLE_AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String GOOGLE_TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String GOOGLE_USERINFO_URL = "https://openidconnect.googleapis.com/v1/userinfo";
    private static final String GOOGLE_SCOPE = "openid email profile";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RestClient restClient;
    private final Map<String, PendingGoogleLogin> pendingLogins = new ConcurrentHashMap<>();
    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;
    private final String frontendUrl;

    public GoogleAuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.google.client-id:}") String clientId,
            @Value("${app.google.client-secret:}") String clientSecret,
            @Value("${app.google.redirect-uri:}") String redirectUri,
            @Value("${app.frontend-url:}") String frontendUrl
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.restClient = RestClient.create();
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
        this.frontendUrl = frontendUrl;
    }

    public boolean isEnabled() {
        return isNotBlank(clientId)
                && isNotBlank(clientSecret)
                && isNotBlank(redirectUri)
                && isNotBlank(frontendUrl);
    }

    public GoogleAuthorizationRequest prepareAuthorizationRequest() {
        if (!isEnabled()) {
            throw new IllegalStateException("Google auth is not configured");
        }

        String state = generateState();
        String authorizationUrl = UriComponentsBuilder.fromUriString(GOOGLE_AUTH_URL)
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("response_type", "code")
                .queryParam("scope", GOOGLE_SCOPE)
                .queryParam("state", state)
                .encode()
                .build()
                .toUriString();

        return new GoogleAuthorizationRequest(authorizationUrl, state);
    }

    public String handleCallback(String code, String returnedState, String storedState) {
        if (!isEnabled()) {
            throw new IllegalStateException("Google auth is not configured");
        }
        if (!isNotBlank(code)) {
            throw new IllegalArgumentException("Missing Google authorization code");
        }
        if (!isNotBlank(returnedState) || !returnedState.equals(storedState)) {
            throw new IllegalArgumentException("Invalid Google OAuth state");
        }

        GoogleTokenResponse tokenResponse = exchangeCodeForTokens(code);
        GoogleUserInfo userInfo = fetchUserInfo(tokenResponse.accessToken());

        if (!userInfo.emailVerified()) {
            throw new IllegalArgumentException("Google account email must be verified");
        }

        User user = findOrCreateUser(userInfo);
        String exchangeCode = createExchangeCode(user);
        return UriComponentsBuilder.fromUriString(frontendUrl)
                .path("/login/callback")
                .queryParam("exchangeCode", exchangeCode)
                .queryParam("provider", "google")
                .build(true)
                .toUriString();
    }

    public LoginResult exchangeCodeForAuth(String exchangeCode, UserDeviceInfo deviceInfo) {
        if (!isNotBlank(exchangeCode)) {
            throw new IllegalArgumentException("Missing Google exchange code");
        }

        PendingGoogleLogin pendingLogin = pendingLogins.remove(exchangeCode);
        if (pendingLogin == null || pendingLogin.expiresAtMillis() < System.currentTimeMillis()) {
            throw new IllegalArgumentException("Google exchange code is invalid or expired");
        }

        User user = userRepository.findById(pendingLogin.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found for exchange code"));

        String refreshToken = jwtService.generateRefreshToken(user, deviceInfo);
        String accessToken = jwtService.generateAccessToken(user, user.getRole());
        return new LoginResult(accessToken, refreshToken, user);
    }

    private String generateState() {
        byte[] stateBytes = new byte[32];
        SECURE_RANDOM.nextBytes(stateBytes);
        return BASE64_URL_ENCODER.encodeToString(stateBytes);
    }

    private String createExchangeCode(User user) {
        cleanupExpiredPendingLogins();

        byte[] codeBytes = new byte[32];
        SECURE_RANDOM.nextBytes(codeBytes);
        String exchangeCode = BASE64_URL_ENCODER.encodeToString(codeBytes);
        pendingLogins.put(exchangeCode, new PendingGoogleLogin(
                user.getId(),
                System.currentTimeMillis() + EXCHANGE_CODE_TTL_MILLIS
        ));
        return exchangeCode;
    }

    private void cleanupExpiredPendingLogins() {
        long now = System.currentTimeMillis();
        pendingLogins.entrySet().removeIf(entry -> entry.getValue().expiresAtMillis() < now);
    }

    private GoogleTokenResponse exchangeCodeForTokens(String code) {
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("code", code);
        formData.add("client_id", clientId);
        formData.add("client_secret", clientSecret);
        formData.add("redirect_uri", redirectUri);
        formData.add("grant_type", "authorization_code");

        GoogleTokenResponse response = restClient.post()
                .uri(GOOGLE_TOKEN_URL)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(formData)
                .retrieve()
                .body(GoogleTokenResponse.class);

        if (response == null || !isNotBlank(response.accessToken())) {
            throw new IllegalStateException("Google token exchange failed");
        }

        return response;
    }

    private GoogleUserInfo fetchUserInfo(String accessToken) {
        GoogleUserInfo response = restClient.get()
                .uri(GOOGLE_USERINFO_URL)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(GoogleUserInfo.class);

        if (response == null || !isNotBlank(response.sub()) || !isNotBlank(response.email())) {
            throw new IllegalStateException("Google user info response is incomplete");
        }

        return response;
    }

    private User findOrCreateUser(GoogleUserInfo userInfo) {
        return userRepository.findByGoogleSub(userInfo.sub())
                .orElseGet(() -> userRepository.findByEmail(userInfo.email())
                        .map(existingUser -> linkExistingUser(existingUser, userInfo.sub()))
                        .orElseGet(() -> createGoogleUser(userInfo)));
    }

    private User linkExistingUser(User existingUser, String googleSub) {
        existingUser.setGoogleSub(googleSub);
        return userRepository.save(existingUser);
    }

    private User createGoogleUser(GoogleUserInfo userInfo) {
        User user = new User();
        user.setUsername(generateUniqueUsername(userInfo));
        user.setEmail(userInfo.email());
        user.setPassword(passwordEncoder.encode(UUID.randomUUID() + "Aa1!"));
        user.setRole("ROLE_USER");
        user.setGoogleSub(userInfo.sub());
        return userRepository.save(user);
    }

    private String generateUniqueUsername(GoogleUserInfo userInfo) {
        String baseUsername = sanitizeUsername(userInfo.name());

        if (baseUsername.isBlank()) {
            baseUsername = sanitizeUsername(userInfo.email().split("@")[0]);
        }

        if (baseUsername.isBlank()) {
            baseUsername = "google_user";
        }

        if (baseUsername.length() < 3) {
            baseUsername = baseUsername + "_user";
        }

        String candidate = baseUsername;
        int suffix = 1;
        while (userRepository.findByUsername(candidate).isPresent()) {
            candidate = baseUsername + suffix++;
        }
        return candidate;
    }

    private String sanitizeUsername(String value) {
        if (value == null) {
            return "";
        }

        return value
                .trim()
                .toLowerCase()
                .replaceAll("\\s+", "_")
                .replaceAll("[^a-z0-9._-]", "_")
                .replaceAll("_+", "_")
                .replaceAll("(^_+)|(_+$)", "");
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    public record GoogleAuthorizationRequest(String authorizationUrl, String state) {
    }

    private record GoogleTokenResponse(
            @JsonProperty("access_token")
            String accessToken
    ) {
    }

    private record GoogleUserInfo(
            String sub,
            String email,
            @JsonProperty("email_verified")
            boolean emailVerified,
            String name
    ) {
    }

    private record PendingGoogleLogin(
            Long userId,
            long expiresAtMillis
    ) {
    }
}
