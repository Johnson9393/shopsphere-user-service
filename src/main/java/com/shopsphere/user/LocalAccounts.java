package com.shopsphere.user;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "shopsphere.cognito.enabled", havingValue = "false", matchIfMissing = true)
class LocalAccounts implements Accounts {
    private final Map<String, String> passwords = new ConcurrentHashMap<>();
    private final ProfileRepository profiles;

    LocalAccounts(ProfileRepository profiles) {
        this.profiles = profiles;
    }

    @Override
    public Map<String, String> register(String email, String password, String name) {
        Profile profile = new Profile();
        profile.setId(UUID.randomUUID().toString());
        profile.setEmail(email);
        profile.setDisplayName(name);
        profile.setCognitoSub(profile.getId());
        profiles.save(profile);
        passwords.put(email, hash(password));
        return Map.of("userId", profile.getId(), "email", email);
    }

    @Override
    public Map<String, String> login(String email, String password) {
        Profile profile = profiles.findByEmail(email).orElseThrow();
        if (!hash(password).equals(passwords.get(email))) {
            throw new IllegalArgumentException("invalid credentials");
        }
        return Map.of("userId", profile.getId(), "email", email, "accessToken", profile.getId());
    }

    private static String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}
