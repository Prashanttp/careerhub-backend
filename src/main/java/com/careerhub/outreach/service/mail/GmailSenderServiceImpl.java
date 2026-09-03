package com.careerhub.outreach.service.mail;

import com.careerhub.outreach.entity.CandidateOutreachProfile;
import com.careerhub.outreach.entity.OutreachLead;
import com.careerhub.outreach.entity.OutreachLeadStatus;
import com.careerhub.outreach.entity.OutreachMessage;
import com.careerhub.outreach.repository.OutreachLeadRepository;
import com.careerhub.outreach.repository.OutreachMessageRepository;
import com.google.api.client.util.Base64;
import com.google.api.services.gmail.Gmail;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.time.Instant;
import java.util.Properties;

@Slf4j
@Service
@RequiredArgsConstructor
public class GmailSenderServiceImpl implements GmailSenderService {

    private final OutreachMessageRepository messageRepository;
    private final OutreachLeadRepository leadRepository;
    private final GmailOAuthService gmailOAuthService;

    @Override
    @Transactional
    public OutreachMessage sendOutreachEmail(Long messageId, Long userId) {
        OutreachMessage message = messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("OutreachMessage not found with id: " + messageId));

        OutreachLead lead = message.getOutreachLead();
        if (lead == null) {
            throw new IllegalStateException("OutreachMessage with id " + messageId + " has no associated OutreachLead");
        }

        CandidateOutreachProfile profile = lead.getCandidateProfile();

        try {
            // 1. Get authorized Gmail client service
            Gmail gmail = gmailOAuthService.getGmailService(userId);

            // 2. Build RFC 2822 MIME message
            MimeMessage mimeMessage = createMimeMessage(message, lead, profile);

            // 3. Encode to Base64URL string
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            mimeMessage.writeTo(buffer);
            byte[] rawMessageBytes = buffer.toByteArray();
            String encodedEmail = Base64.encodeBase64URLSafeString(rawMessageBytes);

            com.google.api.services.gmail.model.Message gmailMessage = new com.google.api.services.gmail.model.Message();
            gmailMessage.setRaw(encodedEmail);

            // 4. Send directly via Google Gmail API
            log.info("Sending outbound email for lead id: {} to: {}", lead.getId(), lead.getContactEmail());
            com.google.api.services.gmail.model.Message sentMessage = gmail.users().messages()
                    .send("me", gmailMessage)
                    .execute();

            // 5. Update message & lead entities on success
            message.setGmailMessageId(sentMessage.getId());
            message.setSentTimestamp(Instant.now());
            message.setErrorMessage(null);
            messageRepository.save(message);

            lead.setStatus(OutreachLeadStatus.SENT);
            leadRepository.save(lead);

            log.info("Outreach email successfully dispatched via Gmail API! Gmail Message ID: {}", sentMessage.getId());
            return message;

        } catch (Exception e) {
            log.error("Failed to dispatch outreach email for message id {} to recipient {}",
                    messageId, lead.getContactEmail(), e);

            message.setErrorMessage("Dispatch failed: " + e.getMessage());
            messageRepository.save(message);

            lead.setStatus(OutreachLeadStatus.FAILED);
            leadRepository.save(lead);

            throw new RuntimeException("Failed to send outreach email via Gmail API: " + e.getMessage(), e);
        }
    }

    private MimeMessage createMimeMessage(OutreachMessage message, OutreachLead lead, CandidateOutreachProfile profile) throws Exception {
        Properties props = new Properties();
        Session session = Session.getDefaultInstance(props, null);

        MimeMessage mimeMessage = new MimeMessage(session);

        // From Candidate
        if (profile != null && profile.getUser() != null && StringUtils.hasText(profile.getUser().getEmail())) {
            String candidateName = profile.getUser().getFirstName() + " " + profile.getUser().getLastName();
            mimeMessage.setFrom(new InternetAddress(profile.getUser().getEmail(), candidateName));
        }

        // To Recipient
        mimeMessage.addRecipient(jakarta.mail.Message.RecipientType.TO, new InternetAddress(lead.getContactEmail()));

        // Subject
        mimeMessage.setSubject(message.getEmailSubject() != null ? message.getEmailSubject() : "Application for " + lead.getRoleTitle(), "UTF-8");

        // Multipart container
        MimeMultipart multipart = new MimeMultipart();

        // 1. HTML Body Part
        MimeBodyPart htmlPart = new MimeBodyPart();
        htmlPart.setContent(message.getEmailBodyHtml() != null ? message.getEmailBodyHtml() : "", "text/html; charset=UTF-8");
        multipart.addBodyPart(htmlPart);

        // 2. Resume PDF Attachment (if present)
        String attachmentPath = message.getResumeAttachmentPath();
        if (!StringUtils.hasText(attachmentPath) && profile != null) {
            attachmentPath = profile.getResumeFilePath();
        }

        if (StringUtils.hasText(attachmentPath)) {
            File attachmentFile = new File(attachmentPath);
            if (attachmentFile.exists() && attachmentFile.isFile()) {
                MimeBodyPart attachmentPart = new MimeBodyPart();
                attachmentPart.attachFile(attachmentFile);

                String candidateName = (profile != null && profile.getUser() != null)
                        ? profile.getUser().getFirstName() + "_" + profile.getUser().getLastName()
                        : "Candidate";
                String attachmentName = "Resume_" + candidateName.replaceAll("\\s+", "_") + ".pdf";

                attachmentPart.setFileName(attachmentName);
                multipart.addBodyPart(attachmentPart);
                log.info("Attached resume PDF: {} ({})", attachmentFile.getAbsolutePath(), attachmentName);
            } else {
                log.warn("Resume attachment file path specified but file does not exist on disk: {}", attachmentPath);
            }
        }

        mimeMessage.setContent(multipart);
        return mimeMessage;
    }
}
