package com.careerhub.outreach.service.mail;

import com.careerhub.outreach.entity.UserGmailToken;
import com.google.api.services.gmail.Gmail;

public interface GmailOAuthService {

    String buildAuthorizationUrl(Long userId);

    UserGmailToken exchangeCodeForTokens(Long userId, String authorizationCode);

    Gmail getGmailService(Long userId);
}
