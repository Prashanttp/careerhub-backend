package com.careerhub.outreach.dto;

import com.careerhub.outreach.entity.OutreachLead;
import com.careerhub.outreach.entity.OutreachLeadStatus;
import com.careerhub.outreach.entity.OutreachMessage;
import lombok.*;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadResponseDto {

    private Long id;
    private String companyName;
    private String roleTitle;
    private String jobDescription;
    private String contactEmail;
    private String sourceUrl;
    private OutreachLeadStatus status;
    private Double matchScore;
    private Long candidateProfileId;
    private List<String> extractedSkills;
    private String emailSubject;
    private String emailBodyHtml;
    private Long messageId;
    private Instant createdAt;

    public static LeadResponseDto fromEntity(OutreachLead lead, OutreachMessage message) {
        List<String> skills = Collections.emptyList();
        if (lead.getCandidateProfile() != null && lead.getCandidateProfile().getExtractedSkills() != null) {
            skills = lead.getCandidateProfile().getExtractedSkills();
        }

        return LeadResponseDto.builder()
                .id(lead.getId())
                .companyName(lead.getCompanyName())
                .roleTitle(lead.getRoleTitle())
                .jobDescription(lead.getJobDescription())
                .contactEmail(lead.getContactEmail())
                .sourceUrl(lead.getSourceUrl())
                .status(lead.getStatus())
                .matchScore(lead.getMatchScore())
                .candidateProfileId(lead.getCandidateProfile() != null ? lead.getCandidateProfile().getId() : null)
                .extractedSkills(skills)
                .emailSubject(message != null ? message.getEmailSubject() : null)
                .emailBodyHtml(message != null ? message.getEmailBodyHtml() : null)
                .messageId(message != null ? message.getId() : null)
                .createdAt(lead.getCreatedAt())
                .build();
    }
}
