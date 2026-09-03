package com.careerhub.outreach.scheduler;

import com.careerhub.outreach.entity.OutreachLead;
import com.careerhub.outreach.entity.OutreachLeadStatus;
import com.careerhub.outreach.entity.OutreachMessage;
import com.careerhub.outreach.repository.OutreachLeadRepository;
import com.careerhub.outreach.repository.OutreachMessageRepository;
import com.careerhub.outreach.service.mail.GmailSenderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class OutreachDispatchScheduler {

    private final OutreachLeadRepository leadRepository;
    private final OutreachMessageRepository messageRepository;
    private final GmailSenderService gmailSenderService;

    @Value("${outreach.daily-limit:35}")
    private int dailyLimit;

    @Value("${outreach.throttle.min-ms:2000}")
    private long minThrottleMs;

    @Value("${outreach.throttle.max-ms:5000}")
    private long maxThrottleMs;

    @Scheduled(fixedDelay = 60000)
    public void processOutreachQueue() {
        Instant startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant();
        long sentToday = messageRepository.countBySentTimestampGreaterThanEqual(startOfDay);

        if (sentToday >= dailyLimit) {
            log.warn("Daily outreach quota guard reached (Sent today: {}/{}). Pausing queue dispatch for today.",
                    sentToday, dailyLimit);
            return;
        }

        List<OutreachLead> queuedLeads = leadRepository.findByStatusOrderByMatchScoreDesc(OutreachLeadStatus.QUEUED);
        if (queuedLeads.isEmpty()) {
            log.debug("Outreach dispatch scheduler running: no QUEUED leads pending.");
            return;
        }

        log.info("Outreach queue processor activated: found {} QUEUED lead(s). Daily Quota: {}/{}",
                queuedLeads.size(), sentToday, dailyLimit);

        for (OutreachLead lead : queuedLeads) {
            // Check quota before each send
            sentToday = messageRepository.countBySentTimestampGreaterThanEqual(startOfDay);
            if (sentToday >= dailyLimit) {
                log.warn("Reached daily limit of {} messages during queue run. Stopping further dispatch.", dailyLimit);
                break;
            }

            Optional<OutreachMessage> messageOpt = messageRepository.findByOutreachLeadId(lead.getId());
            if (messageOpt.isEmpty()) {
                log.error("Queued lead id {} has no associated OutreachMessage. Skipping.", lead.getId());
                continue;
            }

            OutreachMessage message = messageOpt.get();
            Long userId = (lead.getCandidateProfile() != null && lead.getCandidateProfile().getUser() != null)
                    ? lead.getCandidateProfile().getUser().getId()
                    : 1L;

            try {
                // Anti-spam throttling delay to mimic human behavior
                long delayMs = ThreadLocalRandom.current().nextLong(minThrottleMs, maxThrottleMs + 1);
                log.info("Anti-spam throttle applied: waiting {} ms before sending lead id: {} ({})",
                        delayMs, lead.getId(), lead.getCompanyName());
                Thread.sleep(delayMs);

                gmailSenderService.sendOutreachEmail(message.getId(), userId);
                log.info("Scheduler successfully sent outbound email for lead id: {} to {}", lead.getId(), lead.getContactEmail());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Outreach dispatch scheduler interrupted", e);
                break;
            } catch (Exception e) {
                log.error("Error dispatching email for lead id {} (Company: {}): {}",
                        lead.getId(), lead.getCompanyName(), e.getMessage(), e);

                lead.setStatus(OutreachLeadStatus.FAILED);
                leadRepository.save(lead);

                message.setErrorMessage("Dispatch error: " + e.getMessage());
                messageRepository.save(message);
            }
        }
    }
}
