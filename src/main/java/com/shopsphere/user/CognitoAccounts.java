package com.shopsphere.user;

import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthFlowType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.SignUpRequest;

@Service
@ConditionalOnProperty(name = "shopsphere.cognito.enabled", havingValue = "true")
class CognitoAccounts implements Accounts {
    private final ProfileRepository profiles;
    private final CognitoIdentityProviderClient cognito;
    private final String clientId;

    CognitoAccounts(ProfileRepository profiles,
                    @Value("${shopsphere.cognito.region}") String region,
                    @Value("${shopsphere.cognito.client-id}") String clientId) {
        this.profiles = profiles;
        this.clientId = clientId;
        this.cognito = CognitoIdentityProviderClient.builder().region(Region.of(region)).build();
    }

    @Override
    public Map<String, String> register(String email, String password, String name) {
        var response = cognito.signUp(SignUpRequest.builder()
                .clientId(clientId)
                .username(email)
                .password(password)
                .userAttributes(
                        AttributeType.builder().name("email").value(email).build(),
                        AttributeType.builder().name("name").value(name).build())
                .build());
        Profile profile = new Profile();
        profile.setId(UUID.randomUUID().toString());
        profile.setEmail(email);
        profile.setDisplayName(name);
        profile.setCognitoSub(response.userSub());
        profiles.save(profile);
        return Map.of("userId", profile.getId(), "email", email, "userConfirmed", String.valueOf(response.userConfirmed()));
    }

    @Override
    public Map<String, String> login(String email, String password) {
        var result = cognito.initiateAuth(InitiateAuthRequest.builder()
                .clientId(clientId)
                .authFlow(AuthFlowType.USER_PASSWORD_AUTH)
                .authParameters(Map.of("USERNAME", email, "PASSWORD", password))
                .build()).authenticationResult();
        Profile profile = profiles.findByEmail(email).orElseThrow();
        return Map.of(
                "userId", profile.getId(),
                "email", email,
                "accessToken", result.accessToken(),
                "idToken", result.idToken(),
                "refreshToken", result.refreshToken());
    }
}
