package com.cituccs.bhaus.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "tenant_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    public User tenant;
    @Column(nullable = false, length = 120)
    public String description;
    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal amount;
    public LocalDate dueDate;
    public String status = "Unpaid";
    public String method;
    @Column(length = 16)
    public String receiptContentType;
    public LocalDateTime paidAt;
    public LocalDateTime createdAt;

    @PrePersist
    void onCreate() { createdAt = LocalDateTime.now(); }
}
