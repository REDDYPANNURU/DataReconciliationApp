package com.reconciliation.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name = "reconciliation_results")
public class Result {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @JsonIgnore @ManyToOne(optional = false, fetch = FetchType.LAZY) public Job job;
    public String ref;
    public BigDecimal amountA, amountB, difference;
    public LocalDate dateA, dateB;
    public String status;
    @Column(length = 500) public String note;
}
