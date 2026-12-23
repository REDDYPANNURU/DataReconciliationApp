package com.reconciliation.controller;
import com.reconciliation.entity.*;
import com.reconciliation.repository.*;
import com.reconciliation.service.ReconciliationService;
import java.io.IOException;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController @RequestMapping("/api/jobs")
public class JobController {
    private final ReconciliationService service;
    private final JobRepository jobs;
    private final ResultRepository results;
    public JobController(ReconciliationService service, JobRepository jobs, ResultRepository results) {
        this.service = service;
        this.jobs = jobs;
        this.results = results;
    }
    @PostMapping
    public Job create(@RequestParam MultipartFile fileA, @RequestParam MultipartFile fileB,
                      java.security.Principal who) throws IOException {
        return service.run(fileA, fileB, who.getName());
    }
    @GetMapping
    public List<Job> history(java.security.Principal who) {
        return jobs.findByUserUsernameOrderByIdDesc(who.getName());
    }
    @GetMapping("/{id}/results")
    public List<Result> results(@PathVariable Long id, java.security.Principal who) {
        if (!jobs.existsByIdAndUserUsername(id, who.getName()))
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND);
        return results.findByJobIdOrderById(id);
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> bad(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }
}
