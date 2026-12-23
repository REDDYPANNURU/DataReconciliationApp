package com.reconciliation.entity;
import jakarta.persistence.*;
@Entity @Table(name = "users")
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(nullable = false, unique = true, length = 50) public String username;
    @Column(nullable = false, length = 100) public String passwordHash;
}
