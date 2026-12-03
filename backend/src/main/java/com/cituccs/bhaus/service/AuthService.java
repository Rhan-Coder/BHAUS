package com.cituccs.bhaus.service;

import com.cituccs.bhaus.dto.Dtos.*;
import com.cituccs.bhaus.entity.*;
import com.cituccs.bhaus.exception.ApiException;
import com.cituccs.bhaus.repository.*;
import com.cituccs.bhaus.security.Access;
import com.cituccs.bhaus.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {
    private final UserRepository users;
    private final RoomRepository rooms;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    public AuthService(UserRepository users, RoomRepository rooms, PasswordEncoder encoder, JwtUtil jwt) {
        this.users = users;
        this.rooms = rooms;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest r) {
        if (Access.blank(r.username()) || Access.blank(r.password()) || Access.blank(r.fullName()) || Access.blank(r.roomNo()))
            throw ApiException.bad("Fill in all required fields");
        if (r.password().length() < 6) throw ApiException.bad("Password must be at least 6 characters");
        if (users.existsByUsername(r.username().trim()))
            throw new ApiException(HttpStatus.CONFLICT, "Username is already taken");
        Room room = rooms.findByRoomNo(r.roomNo().trim())
                .orElseThrow(() -> ApiException.bad("Room " + r.roomNo() + " does not exist"));
        if (!room.available) throw ApiException.bad("Room " + room.roomNo + " is currently unavailable");
        if (users.countByRoomIdAndRole(room.id, Role.TENANT) >= room.capacity)
            throw ApiException.bad("Room " + room.roomNo + " is full");

        User u = new User();
        u.username = r.username().trim();
        u.passwordHash = encoder.encode(r.password());
        u.fullName = r.fullName().trim();
        u.role = Role.TENANT;
        u.room = room;
        u.contact = Access.blank(r.contact()) ? null : r.contact().trim();
        users.save(u);
        return new AuthResponse(jwt.create(u), UserDto.from(u));
    }

    public AuthResponse login(LoginRequest r) {
        User u = Access.blank(r.username()) ? null : users.findByUsername(r.username().trim()).orElse(null);
        if (u == null || r.password() == null || !encoder.matches(r.password(), u.passwordHash))
            throw ApiException.bad("Wrong username or password");
        return new AuthResponse(jwt.create(u), UserDto.from(u));
    }

    public List<UserDto> tenants() {
        return users.findByRoleOrderByFullName(Role.TENANT).stream().map(UserDto::from).toList();
    }
}
