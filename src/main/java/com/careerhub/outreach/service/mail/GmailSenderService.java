package com.careerhub.outreach.service.mail;

import com.careerhub.outreach.entity.OutreachMessage;

public interface GmailSenderService {

    OutreachMessage sendOutreachEmail(Long messageId, Long userId);
}
