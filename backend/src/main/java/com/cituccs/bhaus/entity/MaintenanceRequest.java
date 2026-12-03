package com.cituccs.bhaus.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_requests")
public class MaintenanceRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "tenant_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    public User tenant;
    @Column(nullable = false, length = 120)
    public String title;
    public String category;
    public String priority;
    @Column(columnDefinition = "TEXT")
    public String description;
    public String status = "Pending";
    public String adminRemarks;
    public LocalDateTime createdAt;

    @PrePersist
    void onCreate() { createdAt = LocalDateTime.now(); }
}
