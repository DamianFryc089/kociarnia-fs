package damianfryc.core.jwt;

import damianfryc.core.exceptions.AuthorizationException;
import damianfryc.core.jwt.models.AccessToken;
import damianfryc.core.jwt.models.RefreshToken;
import damianfryc.core.users.models.User;
import damianfryc.core.users.models.UserDeviceInfo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long accessExpiration;
    private final long refreshExpiration;
    private final RefreshTokenRepository refreshTokenRepository;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.accessExpiration}") long accessExpiration,
            @Value("${jwt.refreshExpiration}") long refreshExpiration,
            RefreshTokenRepository refreshTokenRepository
    ) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpiration = accessExpiration;
        this.refreshExpiration = refreshExpiration;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public String generateAccessToken(User user, String role) {
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("id", user.getId())
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessExpiration))
                .signWith(signingKey)
                .compact();
    }

    public String generateRefreshToken(User user, UserDeviceInfo deviceInfo) {
        String sessionId = UUID.randomUUID().toString();
        Date expiryDate = new Date(System.currentTimeMillis() + refreshExpiration);
        String refreshToken = Jwts.builder()
                .subject(user.getUsername())
                .claim("id", user.getId())
                .claim("jti", sessionId)
                .issuedAt(new Date())
                .expiration(expiryDate)
                .signWith(signingKey)
                .compact();

        RefreshToken tokenEntity = RefreshToken.builder()
                .sessionId(sessionId)
                .user(user)
                .createdAt(new Date())
                .expiryDate(expiryDate)
                .revoked(false)
                .ipAddress(deviceInfo.ipAddress())
                .userAgent(deviceInfo.userAgent())
                .build();
        refreshTokenRepository.save(tokenEntity);
        return refreshToken;
    }

    public void revokeRefreshToken(RefreshToken refreshToken) {
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }

    public AccessToken getAccessTokenFromString(String jwt) {
        Claims claims = extractAllClaims(jwt);
        return new AccessToken(
                jwt,
                claims.getSubject(),
                claims.get("id", Long.class),
                claims.get("role", String.class),
                claims.getIssuedAt(),
                claims.getExpiration()
        );
    }

    public RefreshToken getValidRefreshTokenFromString(String jwt) throws IllegalArgumentException {
        Claims claims = extractAllClaims(jwt);
        if (claims.get("jti", String.class) == null)
            throw new IllegalArgumentException("Invalid refresh token: missing session ID");

        String sessionId = claims.get("jti", String.class);
        RefreshToken refreshToken = refreshTokenRepository.findBySessionId(sessionId);

        if (refreshToken == null || refreshToken.isRevoked() || refreshToken.getExpiryDate().before(new Date()))
            throw new AuthorizationException("Invalid or expired refresh token");

        return refreshToken;
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String jwt) {
        return extractAllClaims(jwt).getSubject();
    }

    public String extractRole(String jwt) {
        return extractAllClaims(jwt).get("role", String.class);
    }

    public Long extractUserId(String jwt) {
        return extractAllClaims(jwt).get("id", Long.class);
    }

    public boolean isTokenValid(String jwt) {
        try {
            return !isTokenExpired(jwt);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isTokenExpired(String jwt) {
        return extractAllClaims(jwt).getExpiration().before(new Date());
    }
}