package com.examly.springapp.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.examly.springapp.model.User;
import com.examly.springapp.repository.UserRepo;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepo userRepo;

    public AdminSeeder(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void run(String... args) {
        String username = System.getenv("ADMIN_USERNAME");
        String password = System.getenv("ADMIN_PASSWORD");
        String email = System.getenv("ADMIN_EMAIL");

        // Only seed when all three variables are set
        if (username == null || username.isBlank()
                || password == null || password.isBlank()
                || email == null || email.isBlank()) {
            return;
        }
        if (userRepo.findByUsername(username).isPresent()) {
            return;
        }

        User admin = new User();
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPassword(new BCryptPasswordEncoder().encode(password));
        admin.setMobileNumber(System.getenv().getOrDefault("ADMIN_MOBILE", "0000000000"));
        admin.setUserRole("ADMIN");
        userRepo.save(admin);
    }
}