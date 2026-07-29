package com.careerhub.controller;

import com.careerhub.dto.*;
import com.careerhub.service.ResumeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping
    public ResponseEntity<ResumeResponse> createResume(@Valid @RequestBody ResumeRequest request) {
        return new ResponseEntity<>(resumeService.createResume(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ResumeResponse>> getAllResumes() {
        return ResponseEntity.ok(resumeService.getAllResumes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResumeResponse> getResume(@PathVariable Long id) {
        return ResponseEntity.ok(resumeService.getResume(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResumeResponse> updateResume(@PathVariable Long id, @Valid @RequestBody ResumeRequest request) {
        return ResponseEntity.ok(resumeService.updateResume(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResume(@PathVariable Long id) {
        resumeService.deleteResume(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/sections")
    public ResponseEntity<ResumeSectionResponse> addSection(
            @PathVariable Long id,
            @Valid @RequestBody ResumeSectionRequest request) {
        return new ResponseEntity<>(resumeService.addSection(id, request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}/sections/{sectionId}")
    public ResponseEntity<ResumeSectionResponse> updateSection(
            @PathVariable Long id,
            @PathVariable Long sectionId,
            @Valid @RequestBody ResumeSectionRequest request) {
        return ResponseEntity.ok(resumeService.updateSection(id, sectionId, request));
    }

    @DeleteMapping("/{id}/sections/{sectionId}")
    public ResponseEntity<Void> deleteSection(
            @PathVariable Long id,
            @PathVariable Long sectionId) {
        resumeService.deleteSection(id, sectionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/export")
    public ResponseEntity<byte[]> exportToPdf(@PathVariable Long id) {
        byte[] pdfBytes = resumeService.exportResumeToPdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("resume.pdf")
                .build());

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
}
