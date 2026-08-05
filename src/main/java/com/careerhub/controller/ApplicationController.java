package com.careerhub.controller;

import com.careerhub.dto.ApplicationRequest;
import com.careerhub.dto.ApplicationResponse;
import com.careerhub.dto.ApplicationStatusUpdateRequest;
import com.careerhub.dto.ApplicationSummaryResponse;
import com.careerhub.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    public ResponseEntity<ApplicationResponse> createApplication(
            @Valid @RequestBody ApplicationRequest request,
            Principal principal) {
        return new ResponseEntity<>(applicationService.createApplication(request, principal.getName()), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> getApplications(Principal principal) {
        return ResponseEntity.ok(applicationService.getApplications(principal.getName()));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApplicationSummaryResponse> getApplicationSummary(Principal principal) {
        return ResponseEntity.ok(applicationService.getApplicationSummary(principal.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplicationById(
            @PathVariable Long id,
            Principal principal) {
        return ResponseEntity.ok(applicationService.getApplicationById(id, principal.getName()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApplicationResponse> updateApplicationStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateRequest request,
            Principal principal) {
        return ResponseEntity.ok(applicationService.updateApplicationStatus(id, request, principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApplication(
            @PathVariable Long id,
            Principal principal) {
        applicationService.deleteApplication(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
