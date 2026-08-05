package com.careerhub.controller;

import com.careerhub.dto.*;
import com.careerhub.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/ats-score")
    public ResponseEntity<AtsScoreResponse> checkAtsScore(@Valid @RequestBody AtsScoreRequest request) {
        return ResponseEntity.ok(aiService.checkAtsScore(request));
    }

    @PostMapping("/tailor")
    public ResponseEntity<String> tailorResume(@Valid @RequestBody TailorRequest request) {
        return ResponseEntity.ok(aiService.tailorResume(request));
    }

    @PostMapping("/summary")
    public ResponseEntity<String> generateSummary(@Valid @RequestBody SummaryRequest request) {
        return ResponseEntity.ok(aiService.generateSummary(request));
    }

    @PostMapping("/bullets")
    public ResponseEntity<List<String>> improveBullets(@Valid @RequestBody BulletsRequest request) {
        return ResponseEntity.ok(aiService.improveBullets(request));
    }

    @PostMapping("/cover-letter")
    public ResponseEntity<String> generateCoverLetter(@Valid @RequestBody CoverLetterRequest request) {
        return ResponseEntity.ok(aiService.generateCoverLetter(request));
    }

    @PostMapping("/skill-gap")
    public ResponseEntity<SkillGapResponse> analyzeSkillGap(@Valid @RequestBody SkillGapRequest request) {
        return ResponseEntity.ok(aiService.analyzeSkillGap(request));
    }
}
