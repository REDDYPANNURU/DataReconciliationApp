package com.reconciliation.repository;
import com.reconciliation.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
public interface JobRepository extends JpaRepository<Job, Long> {
    java.util.List<Job> findByUserUsernameOrderByIdDesc(String username);
    boolean existsByIdAndUserUsername(Long id, String username);
}
