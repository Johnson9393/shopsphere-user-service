package com.shopsphere.user;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@SpringBootApplication
public class UserApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}

@Component
@ConditionalOnProperty(name = "shopsphere.migrate-only", havingValue = "true")
class MigrateOnly implements ApplicationRunner {
    @Override
    public void run(ApplicationArguments args) {
        System.exit(0);
    }
}
