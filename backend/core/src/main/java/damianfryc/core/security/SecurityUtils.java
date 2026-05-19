package damianfryc.core.security;

import damianfryc.core.jwt.models.JwtPrincipal;
import damianfryc.core.users.models.User;
import damianfryc.core.users.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;

    // JWT data
    public Optional<Long> getCurrentUserId() {
        return currentAuthentication()
                .map(Authentication::getPrincipal)
                .flatMap(this::extractUserId);
    }

    // JWT data
    public Optional<String> getCurrentUsername() {
        return currentAuthentication()
                .map(Authentication::getPrincipal)
                .filter(JwtPrincipal.class::isInstance)
                .map(JwtPrincipal.class::cast)
                .map(JwtPrincipal::username)
                .filter(name -> !name.isBlank() && !"anonymousUser".equals(name));
    }

    // JWT data
    public Set<String> getCurrentRoles() {
        return currentAuthentication()
                .map(Authentication::getAuthorities)
                .stream()
                .flatMap(Collection::stream)
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    public boolean hasRole(String role) {
        String expected = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return getCurrentRoles().contains(expected);
    }

    // Data from db
    public Optional<User> getCurrentUser() {
        log.info("Authenticating user");
        return currentAuthentication()
                .map(Authentication::getPrincipal)
                .filter(User.class::isInstance)
                .map(User.class::cast)
                .or(() -> getCurrentUserId().flatMap(userRepository::findById));
    }

    public Optional<Authentication> currentAuthentication() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated);
    }

    private Optional<Long> extractUserId(Object principal) {
        if (principal instanceof User user) {
            return Optional.ofNullable(user.getId());
        }
        if (principal instanceof JwtPrincipal jwtPrincipal) {
            return Optional.ofNullable(jwtPrincipal.id());
        }
        return Optional.empty();
    }
}