package com.careerhub.outreach.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "outreach_messages")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutreachMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "outreach_lead_id", nullable = false)
    private OutreachLead outreachLead;

    @Column(name = "email_subject")
    private String emailSubject;

    @Column(name = "email_body_html", columnDefinition = "TEXT")
    private String emailBodyHtml;

    @Column(name = "resume_attachment_path")
    private String resumeAttachmentPath;

    @Column(name = "sent_timestamp")
    private Instant sentTimestamp;

    @Column(name = "gmail_message_id")
    private String gmailMessageId;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Long getOutreachLeadId() {
        return outreachLead != null ? outreachLead.getId() : null;
    }
}
