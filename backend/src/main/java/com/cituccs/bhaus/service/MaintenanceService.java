package com.cituccs.bhaus.service;

import com.cituccs.bhaus.dto.Dtos.*;
import com.cituccs.bhaus.entity.MaintenanceRequest;
import com.cituccs.bhaus.exception.ApiException;
import com.cituccs.bhaus.repository.*;
import com.cituccs.bhaus.security.Access;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MaintenanceService {
    private static final Map<String, List<String>> NEXT =
            Map.of("Pending", List.of("Ongoing", "Rejected"), "Ongoing", List.of("Done"));
    private static final List<String> CATEGORIES = List.of("Plumbing", "Electrical", "Furniture", "Other");
    private static final List<String> PRIORITIES = List.of("Low", "Medium", "High");

    private final MaintenanceRequestRepository repo;
    private final UserRepository users;

    public MaintenanceService(MaintenanceRequestRepository repo, UserRepository users) {
        this.repo = repo;
        this.users = users;
    }

    public List<MaintenanceDto> list(Long userId, String role) {
        List<MaintenanceRequest> rows = Access.isAdmin(role)
                ? repo.findAllByOrderByCreatedAtDesc()
                : repo.findByTenantIdOrderByCreatedAtDesc(userId);
        return rows.stream().map(MaintenanceDto::from).toList();
    }

    public void create(Long userId, MaintenanceForm f) {
        if (Access.blank(f.title())) throw ApiException.bad("title is required");
        if (!CATEGORIES.contains(f.category())) throw ApiException.bad("Choose a category");
        if (!PRIORITIES.contains(f.priority())) throw ApiException.bad("Choose a priority");
        MaintenanceRequest r = new MaintenanceRequest();
        r.tenant = users.findById(userId).orElseThrow();
        r.title = f.title().trim();
        r.category = f.category();
        r.priority = f.priority();
        r.description = f.description();
        repo.save(r);
    }

    public void updateStatus(Long id, Long userId, String role, StatusChange c) {
        MaintenanceRequest r = repo.findById(id)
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
