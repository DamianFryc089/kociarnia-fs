package damianfryc.core.users;

import damianfryc.core.users.models.User;
import damianfryc.core.users.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class UserSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin.username}")
    private String adminUsername;

    @Value("${app.seed.admin.password}")
    private String adminPassword;

    @Value("${app.seed.admin.email}")
    private String adminEmail;

    @Value("${app.seed.user.username}")
    private String userUsername;

    @Value("${app.seed.user.password}")
    private String userPassword;

    @Value("${app.seed.user.email}")
    private String userEmail;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    User.builder()
                            .username(adminUsername)
                            .password(passwordEncoder.encode(adminPassword))
                            .email(adminEmail)
                            .role("ROLE_ADMIN")
                            .build(),
                    User.builder()
                            .username(userUsername)
                            .password(passwordEncoder.encode(userPassword))
                            .email(userEmail)
                            .role("ROLE_USER")
                            .build()
            ));
            log.info("Users seeded successfully.");
        }
    }
}