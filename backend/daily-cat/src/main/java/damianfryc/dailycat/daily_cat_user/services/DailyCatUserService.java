package damianfryc.dailycat.daily_cat_user.services;

import damianfryc.core.users.models.User;
import damianfryc.core.users.repositories.UserRepository;
import damianfryc.dailycat.daily_cat_user.dto.DailyCatUserInfo;
import damianfryc.dailycat.daily_cat_user.mappers.DailyCatUserMapper;
import damianfryc.dailycat.daily_cat_user.models.DailyCatUser;
import damianfryc.dailycat.daily_cat_user.repositories.DailyCatUserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DailyCatUserService {
    private final DailyCatUserRepository dailyCatUserRepository;
    private final UserRepository userRepository;

    public DailyCatUser getOrCreateUser(Long userId) {
        return dailyCatUserRepository.findById(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException("User not found"));

                    DailyCatUser newUser = DailyCatUser.builder()
                            .user(user)
                            .build();

                    return dailyCatUserRepository.save(newUser);
                });
    }

    public DailyCatUser getUserById(long id) {
        return dailyCatUserRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public DailyCatUserInfo getUserInfo(Long userId) {
        DailyCatUser user = getOrCreateUser(userId);
        return DailyCatUserMapper.mapToValue(user);
    }
}
