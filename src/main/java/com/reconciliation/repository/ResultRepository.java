package com.reconciliation.repository;
import com.reconciliation.entity.Result;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByJobIdOrderById(Long jobId);
}
