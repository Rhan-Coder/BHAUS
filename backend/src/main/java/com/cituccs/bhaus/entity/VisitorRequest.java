package com.cituccs.bhaus.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "visitor_requests")
public class VisitorRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "tenant_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    public User tenant;
    @Column(nullable = false, length = 100)
    public String visitorName;
    @Column(nullable = false, length = 150)
    public String purpose;
    public LocalDate visitDate;
    public LocalTime timeIn;
    public LocalTime timeOut;
    public int numGuests = 1;
    public String status = "Pending";
    public String adminRemarks;
    public LocalDateTime createdAt;

    @PrePersist
    void onCreate() { createdAt = LocalDateTime.now(); }
}
