package com.cituccs.bhaus.service;

import java.time.LocalTime;
import com.cituccs.bhaus.dto.Dtos.*;
import com.cituccs.bhaus.entity.VisitorRequest;
import com.cituccs.bhaus.exception.ApiException;
import com.cituccs.bhaus.repository.*;
import com.cituccs.bhaus.security.Access;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class VisitorService {
    private static final Map<String, List<String>> NEXT = Map.of("Pending", List.of("Approved", "Rejected"));
    
    private static final LocalTime CURFEW = LocalTime.of(22, 0); // 10:00 PM
    private final VisitorRequestRepository repo;
    private final UserRepository users;

    public VisitorService(VisitorRequestRepository repo, UserRepository users) {
        this.repo = repo;
        this.users = users;
    }

    public List<VisitorDto> list(Long userId, String role) {
        List<VisitorRequest> rows = Access.isAdmin(role)
                ? repo.findAllByOrderByCreatedAtDesc()
                : repo.findByTenantIdOrderByCreatedAtDesc(userId);
        return rows.stream().map(VisitorDto::from).toList();
    }

    public void create(Long userId, VisitorForm f) {
        if (Access.blank(f.visitorName())) throw ApiException.bad("visitor name is required");
        if (Access.blank(f.purpose())) throw ApiException.bad("purpose is required");
        if (f.visitDate() == null) throw ApiException.bad("visit date is required");
        if (f.timeIn() == null || f.timeOut() == null) throw ApiException.bad("time in and time out are required");
        if (f.visitDate().isBefore(LocalDate.now())) throw ApiException.bad("Visit date cannot be in the past");
        if (!f.timeOut().isAfter(f.timeIn())) throw ApiException.bad("Time out must be after time in");
        if (f.timeIn().isAfter(CURFEW) || f.timeOut().isAfter(CURFEW))
    throw ApiException.bad("Visitors are not allowed after the 10:00 PM curfew");

        VisitorRequest r = new VisitorRequest();
        r.tenant = users.findById(userId).orElseThrow();
        r.visitorName = f.visitorName().trim();
        r.purpose = f.purpose().trim();
        r.visitDate = f.visitDate();
        r.timeIn = f.timeIn();
        r.timeOut = f.timeOut();
        r.numGuests = Math.min(Math.max(f.numGuests() == null ? 1 : f.numGuests(), 1), 10);
        repo.save(r);
    }

    public void updateStatus(Long id, Long userId, String role, StatusChange c) {
        VisitorRequest r = repo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Not found"));
        if (Access.isAdmin(role)) {
            if (!NEXT.getOrDefault(r.status, List.of()).contains(c.status()))
                throw ApiException.bad("Cannot change " + r.status + " to " + c.status());
            if (!Access.blank(c.remarks())) r.adminRemarks = c.remarks().trim();
        } else if (!r.tenant.id.equals(userId) || !"Pending".equals(r.status) || !"Cancelled".equals(c.status())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not allowed");
        }
        r.status = c.status();
        repo.save(r);
    }
}
