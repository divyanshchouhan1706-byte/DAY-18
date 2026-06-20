package com.javabank.jwt_auth_api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // GET /users — ADMIN only
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // GET /users/profile — Any authenticated user
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(Map.of(
            "username", user.getUsername(),
            "email", user.getEmail(),
            "role", user.getRole()
        ));
    }

    // PUT /users/{id}/role — ADMIN only
    @PutMapping("/{id}/role")
    public ResponseEntity<?> updateRole(@PathVariable Long id, @RequestParam String role) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found: " + id));
        Role newRole = Role.valueOf(role.toUpperCase().startsWith("ROLE_")
            ? role.toUpperCase() : "ROLE_" + role.toUpperCase());
        user.setRole(newRole);
        userRepository.save(user);
        return ResponseEntity.ok(Map.of(
            "message", "Role updated successfully",
            "username", user.getUsername(),
            "newRole", user.getRole()
        ));
    }
}
