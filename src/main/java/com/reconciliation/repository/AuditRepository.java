package com.reconciliation.repository;
import com.reconciliation.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AuditRepository extends JpaRepository<AuditLog, Long> {}
