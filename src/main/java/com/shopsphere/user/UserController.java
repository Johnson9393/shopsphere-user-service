package com.shopsphere.user;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class UserController {
    private final Accounts accounts;
    private final ProfileRepository profiles;

    UserController(Accounts accounts, ProfileRepository profiles) {
        this.accounts = accounts;
        this.profiles = profiles;
    }

    @GetMapping("/health")
    Map<String, String> health() {
        return Map.of("status", "healthy", "service", "user-service");
    }

    @PostMapping("/api/v1/users/register")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, String> register(@RequestBody Map<String, String> body) {
        return accounts.register(body.get("email"), body.get("password"), body.getOrDefault("name", body.get("email")));
    }

    @PostMapping("/api/v1/users/login")
    Map<String, String> login(@RequestBody Map<String, String> body) {
        return accounts.login(body.get("email"), body.get("password"));
    }

    @GetMapping("/api/v1/users/profile")
    Profile profile(@RequestHeader("X-User-Id") String userId) {
        return profiles.findById(userId).orElseThrow();
    }

    @PutMapping("/api/v1/users/profile")
    Profile update(@RequestHeader("X-User-Id") String userId, @RequestBody Map<String, String> body) {
        Profile profile = profiles.findById(userId).orElseThrow();
        profile.setDisplayName(body.getOrDefault("name", profile.getDisplayName()));
        return profiles.save(profile);
    }
}
