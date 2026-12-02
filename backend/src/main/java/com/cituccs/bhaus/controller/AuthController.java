package com.cituccs.bhaus.controller;

import com.cituccs.bhaus.dto.Dtos.*;
import com.cituccs.bhaus.service.AuthService;
import com.cituccs.bhaus.service.RoomService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    private final RoomService roomService;

    public AuthController(AuthService service, RoomService roomService) {
        this.service = service;
        this.roomService = roomService;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest r) { return service.register(r); }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest r) { return service.login(r); }

    // all rooms with their slots, for the register form (no login needed)
    @GetMapping("/rooms")
    public List<RoomOptionDto> rooms() { return roomService.options(); }
}
