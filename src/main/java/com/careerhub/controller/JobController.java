package com.careerhub.controller;

import com.careerhub.dto.JobMatchResponse;
import com.careerhub.dto.JobResponse;
import com.careerhub.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping
    public ResponseEntity<List<JobResponse>> searchJobs(@RequestParam(value = "search", required = false) String search) {
        return ResponseEntity.ok(jobService.searchJobs(search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @GetMapping("/match/{resumeId}")
    public ResponseEntity<List<JobMatchResponse>> getMatchingJobs(
            @PathVariable Long resumeId,
            Principal principal) {
        return ResponseEntity.ok(jobService.getMatchingJobsForResume(resumeId, principal.getName()));
    }
}
