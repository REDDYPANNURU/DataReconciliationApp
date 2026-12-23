package com.reconciliation.controller;
import com.reconciliation.repository.*;
import com.reconciliation.service.ReportService;
import java.io.IOException;
import java.security.Principal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
public class ReportController {
    private final JobRepository jobs;
    private final ResultRepository results;
    private final ReportService reports;
    public ReportController(JobRepository jobs, ResultRepository results, ReportService reports) {
        this.jobs = jobs;
        this.results = results;
        this.reports = reports;
    }
    @GetMapping("/api/jobs/{id}/report/{type}")
    public ResponseEntity<byte[]> download(@PathVariable Long id, @PathVariable String type, Principal who) throws IOException {
        if (!jobs.existsByIdAndUserUsername(id, who.getName()) || !(type.equals("pdf") || type.equals("xlsx")))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        var job = jobs.findById(id).orElseThrow();
        var rows = results.findByJobIdOrderById(id);
        byte[] body = type.equals("pdf") ? reports.pdf(job, rows) : reports.excel(job, rows);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=job-" + id + "." + type)
            .contentType(MediaType.APPLICATION_OCTET_STREAM).body(body);
    }
}
