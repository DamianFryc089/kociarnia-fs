package damianfryc.core.users.controllers;

import damianfryc.core.users.dto.UserValue;
import damianfryc.core.users.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@Tag(name = "Core", description = "Core api endpoints for Kociarnia")
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // -------------------- GET --------------------

    @GetMapping()
    @Operation(summary = "Get the list of all users (admin only)")
    @PreAuthorize("isAuthenticated() and hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<UserValue>> getUsers() {
        List<UserValue> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

}