package com.careerhub.outreach.controller;

import com.careerhub.outreach.dto.CandidateProfileResponseDto;
import com.careerhub.outreach.dto.OutreachMessageResponseDto;
import com.careerhub.outreach.entity.CandidateOutreachProfile;
import com.careerhub.outreach.entity.OutreachMessage;
import com.careerhub.outreach.repository.CandidateOutreachProfileRepository;
import com.careerhub.outreach.repository.OutreachMessageRepository;
import com.careerhub.outreach.service.PitchGeneratorService;
import com.careerhub.outreach.service.ResumeParserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/v1/outreach")
@RequiredArgsConstructor
public class OutreachController {

    private final ResumeParserService resumeParserService;
    private final PitchGeneratorService pitchGeneratorService;
    private final CandidateOutreachProfileRepository profileRepository;
    private final OutreachMessageRepository messageRepository;

    @PostMapping(value = "/resume/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CandidateProfileResponseDto> uploadResume(
            @RequestParam("userId") Long userId,
            @RequestParam("file") MultipartFile file) {
        log.info("Received resume upload request for user id: {}, filename: {}", userId, file.getOriginalFilename());

        CandidateOutreachProfile profile = resumeParserService.parseAndSaveProfile(userId, file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CandidateProfileResponseDto.fromEntity(profile));
    }

    @PostMapping("/leads/{leadId}/generate-pitch")
    public ResponseEntity<OutreachMessageResponseDto> generatePitch(
            @PathVariable("leadId") Long leadId,
            @RequestParam("profileId") Long profileId) {
        log.info("Received generate pitch request for lead id: {} with profile id: {}", leadId, profileId);

        OutreachMessage message = pitchGeneratorService.generatePitchForLead(leadId, profileId);
        return ResponseEntity.ok(OutreachMessageResponseDto.fromEntity(message));
    }

    @GetMapping("/profiles/{userId}")
    public ResponseEntity<CandidateProfileResponseDto> getProfileByUserId(@PathVariable("userId") Long userId) {
        return profileRepository.findByUserId(userId)
                .map(profile -> ResponseEntity.ok(CandidateProfileResponseDto.fromEntity(profile)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/messages/{leadId}")
    public ResponseEntity<OutreachMessageResponseDto> getMessageByLeadId(@PathVariable("leadId") Long leadId) {
        return messageRepository.findByOutreachLeadId(leadId)
                .map(message -> ResponseEntity.ok(OutreachMessageResponseDto.fromEntity(message)))
                .orElse(ResponseEntity.notFound().build());
    }
}
