package damianfryc.core.users.services;

import damianfryc.core.users.dto.UserValue;
import damianfryc.core.users.models.User;
import damianfryc.core.users.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User findUserById(Long id) throws IllegalArgumentException {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User findByUsername(String username) throws IllegalArgumentException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public void validatePassword(String password) throws IllegalArgumentException {
        List<String> errors = new ArrayList<>();

        if (password == null || password.isEmpty()) {
            errors.add("Password cannot be null or empty");
        } else {
            if (password.length() < 8) errors.add("At least 8 characters");
            if (!password.matches(".*[A-Z].*")) errors.add("At least one uppercase letter");
            if (!password.matches(".*[a-z].*")) errors.add("At least one lowercase letter");
            if (!password.matches(".*\\d.*")) errors.add("At least one digit");
            if (!password.matches(".*[!@#$%^&*()].*")) errors.add("At least one special character (!@#$%^&*)");
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.valueOf(errors));
        }
    }

    public void validateUsernameUnique(Long id, String username) {
        userRepository.findByUsername(username).ifPresent(existingUser -> {
            if (id == null || !Objects.equals(existingUser.getId(), id)) {
                throw new IllegalArgumentException("Username already used.");
            }
        });
    }

    public void validateEmailUnique(Long id, String email) {
        userRepository.findByEmail(email).ifPresent(existingUser -> {
            if (id == null || !Objects.equals(existingUser.getId(), id)) {
                throw new IllegalArgumentException("Email already used.");
            }
        });
    }

    public void save(User user) {
        userRepository.save(user);
    }

    public List<UserValue> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> new UserValue(user.getId(), user.getUsername(), user.getEmail(), user.getRole()))
                .toList();
    }
}
