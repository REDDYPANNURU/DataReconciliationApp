package com.reconciliation.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "reconciliation_jobs")
public class Job {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @com.fasterxml.jackson.annotation.JsonIgnore @ManyToOne(fetch = FetchType.LAZY) public AppUser user;
    public String fileA;
    public String fileB;
    public LocalDateTime createdAt = LocalDateTime.now();
}
