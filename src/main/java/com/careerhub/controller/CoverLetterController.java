package com.careerhub.controller;

import com.careerhub.dto.CoverLetterCreateRequest;
import com.careerhub.dto.CoverLetterResponse;
import com.careerhub.dto.CoverLetterUpdateRequest;
import com.careerhub.service.CoverLetterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cover-letters")
@RequiredArgsConstructor
public class CoverLetterController {

    private final CoverLetterService coverLetterService;

    @PostMapping
    public ResponseEntity<CoverLetterResponse> createCoverLetter(
            @Valid @RequestBody CoverLetterCreateRequest request,
            Principal principal) {
        return new ResponseEntity<>(coverLetterService.createCoverLetter(request, principal.getName()), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CoverLetterResponse>> getCoverLetters(Principal principal) {
        return ResponseEntity.ok(coverLetterService.getCoverLetters(principal.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CoverLetterResponse> getCoverLetterById(
            @PathVariable Long id,
            Principal principal) {
        return ResponseEntity.ok(coverLetterService.getCoverLetterById(id, principal.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CoverLetterResponse> updateCoverLetter(
            @PathVariable Long id,
            @Valid @RequestBody CoverLetterUpdateRequest request,
            Principal principal) {
        return ResponseEntity.ok(coverLetterService.updateCoverLetter(id, request, principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCoverLetter(
            @PathVariable Long id,
            Principal principal) {
        coverLetterService.deleteCoverLetter(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> exportToPdf(
            @PathVariable Long id,
            Principal principal) {
        byte[] pdfBytes = coverLetterService.exportCoverLetterToPdf(id, principal.getName());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("cover_letter.pdf")
                .build());

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
}
