package com.careerhub.outreach.dto;

import com.careerhub.outreach.entity.OutreachLeadStatus;
import com.careerhub.outreach.entity.OutreachMessage;
import lombok.*;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutreachMessageResponseDto {

    private Long id;
    private Long outreachLeadId;
    private OutreachLeadStatus leadStatus;
    private Double matchScore;
    private String emailSubject;
    private String emailBodyHtml;
    private String resumeAttachmentPath;
    private Instant sentTimestamp;
    private String gmailMessageId;
    private String errorMessage;
    private Instant createdAt;

    public static OutreachMessageResponseDto fromEntity(OutreachMessage message) {
        return OutreachMessageResponseDto.builder()
                .id(message.getId())
                .outreachLeadId(message.getOutreachLeadId())
                .leadStatus(message.getOutreachLead() != null ? message.getOutreachLead().getStatus() : null)
                .matchScore(message.getOutreachLead() != null ? message.getOutreachLead().getMatchScore() : null)
                .emailSubject(message.getEmailSubject())
                .emailBodyHtml(message.getEmailBodyHtml())
                .resumeAttachmentPath(message.getResumeAttachmentPath())
                .sentTimestamp(message.getSentTimestamp())
                .gmailMessageId(message.getGmailMessageId())
                .errorMessage(message.getErrorMessage())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
