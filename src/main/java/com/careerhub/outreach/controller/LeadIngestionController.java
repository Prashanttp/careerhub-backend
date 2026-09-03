package com.careerhub.outreach.controller;

import com.careerhub.outreach.dto.DashboardStatsDto;
import com.careerhub.outreach.dto.LeadResponseDto;
import com.careerhub.outreach.dto.ManualLeadRequestDto;
import com.careerhub.outreach.entity.CandidateOutreachProfile;
import com.careerhub.outreach.entity.OutreachLead;
import com.careerhub.outreach.entity.OutreachLeadStatus;
import com.careerhub.outreach.entity.OutreachMessage;
import com.careerhub.outreach.repository.CandidateOutreachProfileRepository;
import com.careerhub.outreach.repository.OutreachLeadRepository;
import com.careerhub.outreach.repository.OutreachMessageRepository;
import com.careerhub.outreach.repository.UserGmailTokenRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/v1/outreach")
@RequiredArgsConstructor
public class LeadIngestionController {

    private final OutreachLeadRepository leadRepository;
    private final OutreachMessageRepository messageRepository;
    private final CandidateOutreachProfileRepository profileRepository;
    private final UserGmailTokenRepository tokenRepository;

    @PostMapping("/leads/manual")
    public ResponseEntity<LeadResponseDto> createManualLead(@Valid @RequestBody ManualLeadRequestDto dto) {
        log.info("Received manual lead creation request for company: {}, role: {}", dto.getCompanyName(), dto.getRoleTitle());

        CandidateOutreachProfile profile = null;
        if (dto.getCandidateProfileId() != null) {
            profile = profileRepository.findById(dto.getCandidateProfileId()).orElse(null);
        }
        if (profile == null) {
            // Default to first profile if available
            profile = profileRepository.findAll().stream().findFirst().orElse(null);
        }

        OutreachLead lead = OutreachLead.builder()
                .companyName(dto.getCompanyName())
                .roleTitle(dto.getRoleTitle())
                .contactEmail(dto.getContactEmail())
                .jobDescription(dto.getJobDescription())
                .sourceUrl(dto.getSourceUrl())
                .candidateProfile(profile)
                .status(OutreachLeadStatus.DISCOVERED)
                .matchScore(0.0)
                .build();

        OutreachLead savedLead = leadRepository.save(lead);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(LeadResponseDto.fromEntity(savedLead, null));
    }

    @PostMapping("/leads/{id}/queue")
    public ResponseEntity<LeadResponseDto> queueLead(@PathVariable("id") Long id) {
        OutreachLead lead = leadRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("OutreachLead not found with id: " + id));

        lead.setStatus(OutreachLeadStatus.QUEUED);
        OutreachLead savedLead = leadRepository.save(lead);

        Optional<OutreachMessage> messageOpt = messageRepository.findByOutreachLeadId(id);
        return ResponseEntity.ok(LeadResponseDto.fromEntity(savedLead, messageOpt.orElse(null)));
    }

    @PostMapping("/leads/batch-queue")
    public ResponseEntity<Map<String, Object>> batchQueueLeads(
            @RequestParam(value = "minScore", defaultValue = "70.0") Double minScore) {
        List<OutreachLead> leads = leadRepository.findAll();
        int queuedCount = 0;

        for (OutreachLead lead : leads) {
            if ((lead.getStatus() == OutreachLeadStatus.PITCH_GENERATED || lead.getStatus() == OutreachLeadStatus.DISCOVERED)
                    && lead.getMatchScore() != null && lead.getMatchScore() >= minScore) {
                lead.setStatus(OutreachLeadStatus.QUEUED);
                leadRepository.save(lead);
                queuedCount++;
            }
        }

        log.info("Batch queued {} lead(s) with matchScore >= {}", queuedCount, minScore);
        return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "queuedCount", queuedCount,
                "minScore", minScore
        ));
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<DashboardStatsDto> getDashboardStats(
            @RequestParam(value = "userId", defaultValue = "1") Long userId) {
        long totalLeads = leadRepository.count();
        long totalSent = leadRepository.countByStatus(OutreachLeadStatus.SENT);
        long totalQueued = leadRepository.countByStatus(OutreachLeadStatus.QUEUED);

        Instant startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant();
        long sentToday = messageRepository.countBySentTimestampGreaterThanEqual(startOfDay);

        boolean gmailConnected = tokenRepository.findByUserId(userId).isPresent();

        DashboardStatsDto stats = DashboardStatsDto.builder()
                .totalLeads(totalLeads)
                .totalSent(totalSent)
                .totalQueued(totalQueued)
                .sentToday(sentToday)
                .dailyLimit(35)
                .gmailConnected(gmailConnected)
                .build();

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/leads")
    public ResponseEntity<List<LeadResponseDto>> getAllLeads() {
        List<OutreachLead> leads = leadRepository.findAll();
        List<LeadResponseDto> dtoList = leads.stream()
                .map(lead -> {
                    OutreachMessage msg = messageRepository.findByOutreachLeadId(lead.getId()).orElse(null);
                    return LeadResponseDto.fromEntity(lead, msg);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtoList);
    }
}
