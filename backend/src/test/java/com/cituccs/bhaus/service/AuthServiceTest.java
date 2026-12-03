package com.cituccs.bhaus.service;

import com.cituccs.bhaus.dto.Dtos.RegisterRequest;
import com.cituccs.bhaus.entity.Room;
import com.cituccs.bhaus.exception.ApiException;
import com.cituccs.bhaus.repository.RoomRepository;
import com.cituccs.bhaus.repository.UserRepository;
import com.cituccs.bhaus.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock private UserRepository users;
    @Mock private RoomRepository rooms;
    @Mock private PasswordEncoder encoder;
    @Mock private JwtUtil jwt;
    @InjectMocks private AuthService service;

    @Test
    void registrationRejectsUnavailableRoom() {
        Room room = new Room("101", 2, null);
        room.available = false;
        when(users.existsByUsername("tenant")).thenReturn(false);
        when(rooms.findByRoomNo("101")).thenReturn(Optional.of(room));

        RegisterRequest request = new RegisterRequest("tenant", "secret123", "Tenant Name", "101", null);

        ApiException error = assertThrows(ApiException.class, () -> service.register(request));

        assertEquals("Room 101 is currently unavailable", error.getMessage());
        verify(users, never()).save(any());
    }
}
