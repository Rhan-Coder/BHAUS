package com.cituccs.bhaus.config;

import com.cituccs.bhaus.entity.*;
import com.cituccs.bhaus.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

// Runs on startup. Creates rooms, the admin account and a sample tenant ONLY when the database is empty.
@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final RoomRepository rooms;
    private final PaymentRepository payments;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, RoomRepository rooms, PaymentRepository payments, PasswordEncoder encoder) {
        this.users = users;
        this.rooms = rooms;
        this.payments = payments;
        this.encoder = encoder;
    }

    private User make(String username, String password, String fullName, Role role, Room room) {
        User u = new User();
        u.username = username;
        u.passwordHash = encoder.encode(password);
        u.fullName = fullName;
        u.role = role;
        u.room = room;
        return users.save(u);
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;
        for (String no : new String[]{"101", "102", "103", "104", "105", "201", "202", "203", "204", "205"})
            rooms.save(new Room(no, 2, new BigDecimal("3500")));

        make("admin", "admin123", "Boarding House Admin", Role.ADMIN, null);
        User juan = make("juan", "tenant123", "Juan Reyes", Role.TENANT, rooms.findByRoomNo("204").orElseThrow());

        Payment p = new Payment();
        p.tenant = juan;
        p.description = "Monthly rent - Room 204";
        p.amount = new BigDecimal("3500");
        p.dueDate = LocalDate.now().plusDays(7);
        payments.save(p);
        System.out.println("Seeded. Login: admin / admin123  and  juan / tenant123");
    }
}
