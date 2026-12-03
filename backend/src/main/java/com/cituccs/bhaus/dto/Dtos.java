package com.cituccs.bhaus.dto;

import com.cituccs.bhaus.entity.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    // ----- requests from the React app -----
    public record LoginRequest(String username, String password) {}
    public record RegisterRequest(String username, String password, String fullName, String roomNo, String contact) {}
    public record StatusChange(String status, String remarks) {}
    public record PayRequest(String method) {}
    public record MaintenanceForm(String title, String category, String priority, String description) {}
    public record VisitorForm(String visitorName, String purpose, LocalDate visitDate,
                              LocalTime timeIn, LocalTime timeOut, Integer numGuests) {}
    public record BillForm(Long tenantId, String description, BigDecimal amount, LocalDate dueDate) {}

    // ----- responses -----
    private static String roomOf(User u) { return u.room == null ? null : u.room.roomNo; }

    public record UserDto(Long id, String username, String fullName, String role, String roomNo, String contact) {
        public static UserDto from(User u) {
            return new UserDto(u.id, u.username, u.fullName, u.role.name().toLowerCase(), roomOf(u), u.contact);
        }
    }

    public record AuthResponse(String token, UserDto user) {}

    public record MaintenanceDto(Long id, String title, String category, String priority, String description,
                                 String status, String adminRemarks, LocalDateTime createdAt,
                                 String tenantName, String roomNo) {
        public static MaintenanceDto from(MaintenanceRequest r) {
            return new MaintenanceDto(r.id, r.title, r.category, r.priority, r.description, r.status,
                    r.adminRemarks, r.createdAt, r.tenant.fullName, roomOf(r.tenant));
        }
    }

    public record VisitorDto(Long id, String visitorName, String purpose, LocalDate visitDate, LocalTime timeIn,
                             LocalTime timeOut, int numGuests, String status, String adminRemarks,
                             LocalDateTime createdAt, String tenantName, String roomNo) {
        public static VisitorDto from(VisitorRequest r) {
            return new VisitorDto(r.id, r.visitorName, r.purpose, r.visitDate, r.timeIn, r.timeOut, r.numGuests,
                    r.status, r.adminRemarks, r.createdAt, r.tenant.fullName, roomOf(r.tenant));
        }
    }

    public record PaymentDto(Long id, String description, BigDecimal amount, LocalDate dueDate, String status,
                             String method, LocalDateTime paidAt, LocalDateTime createdAt,
                             String tenantName, String roomNo, boolean hasReceipt) {
        public static PaymentDto from(Payment p) {
            return new PaymentDto(p.id, p.description, p.amount, p.dueDate, p.status, p.method, p.paidAt,
                    p.createdAt, p.tenant.fullName, roomOf(p.tenant), p.receiptContentType != null);
        }
    }

    // ----- rooms -----
    public record RoomForm(String roomNo, Integer capacity, BigDecimal monthlyRate, Boolean available) {}
    public record MoveForm(Long tenantId, Long roomId) {}

    public record OccupantDto(Long id, String username, String fullName, String contact) {
        public static OccupantDto from(User u) {
            return new OccupantDto(u.id, u.username, u.fullName, u.contact);
        }
    }

    public record RoomDto(Long id, String roomNo, int capacity, BigDecimal monthlyRate,
                          boolean available, int occupied, List<OccupantDto> tenants) {}

    // public list for the register form (no tenant names)
    public record RoomOptionDto(Long id, String roomNo, int capacity, int occupied, boolean available) {}
}
