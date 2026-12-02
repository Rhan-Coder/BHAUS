package com.cituccs.bhaus.config;

import com.cituccs.bhaus.entity.Role;
import com.cituccs.bhaus.entity.User;
import com.cituccs.bhaus.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Runs on startup. Creates ONLY the admin account (if missing).
// Rooms and tenants start empty: the admin adds rooms, then tenants register.
@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.existsByUsername("admin")) return;
        User u = new User();
        u.username = "admin";
        u.passwordHash = encoder.encode("admin123");
        u.fullName = "Boarding House Admin";
        u.role = Role.ADMIN;
        users.save(u);
        System.out.println("Admin created. Login: admin / admin123. Add rooms from the Rooms page.");
    }
}
