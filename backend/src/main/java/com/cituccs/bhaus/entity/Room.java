package com.cituccs.bhaus.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "rooms")
public class Room {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true, length = 10)
    public String roomNo;
    public int capacity = 1;
    @Column(precision = 10, scale = 2)
    public BigDecimal monthlyRate;

    public Room() {}
    public Room(String roomNo, int capacity, BigDecimal monthlyRate) {
        this.roomNo = roomNo;
        this.capacity = capacity;
        this.monthlyRate = monthlyRate;
    }
}
