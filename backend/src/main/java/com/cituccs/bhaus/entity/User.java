package com.cituccs.bhaus.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true, length = 50)
    public String username;
    @Column(nullable = false)
    public String passwordHash;
    @Column(nullable = false, length = 100)
    public String fullName;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public Role role;
    public String contact;
    @ManyToOne
    @JoinColumn(name = "room_id")
    public Room room;
}
