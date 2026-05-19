package damianfryc.dailycat.daily_cat_user;

import damianfryc.core.users.models.User;
import damianfryc.core.users.repositories.UserRepository;
import damianfryc.dailycat.daily_cat_user.models.DailyCatUser;
import damianfryc.dailycat.daily_cat_user.repositories.DailyCatUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@Order(3)
@RequiredArgsConstructor
public class DailyCatUserSeeder implements CommandLineRunner {

    private final DailyCatUserRepository dailyCatUserRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (dailyCatUserRepository.count() == 0) {
            List<User> users = userRepository.findAll();

            List<DailyCatUser> dailyCatUsers = users.stream()
                    .map(user -> DailyCatUser.builder()
                            .user(user)
                            .build())
                    .toList();

            dailyCatUserRepository.saveAll(dailyCatUsers);
            log.info("Daily cat users seeded successfully.");
        }
    }
}