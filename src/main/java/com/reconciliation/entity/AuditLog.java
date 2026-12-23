package com.reconciliation.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "audit_logs")
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(optional = false) public AppUser user;
    public String action;
    public LocalDateTime createdAt = LocalDateTime.now();
}
