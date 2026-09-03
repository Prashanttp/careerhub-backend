package com.careerhub.outreach.controller;

import com.careerhub.outreach.dto.OutreachMessageResponseDto;
import com.careerhub.outreach.entity.OutreachMessage;
import com.careerhub.outreach.entity.UserGmailToken;
import com.careerhub.outreach.service.mail.GmailOAuthService;
import com.careerhub.outreach.service.mail.GmailSenderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/outreach")
@RequiredArgsConstructor
public class GmailOAuthController {

    private final GmailOAuthService gmailOAuthService;
    private final GmailSenderService gmailSenderService;

    @GetMapping("/oauth2/authorize")
    public RedirectView authorizeGmail(@RequestParam("userId") Long userId) {
        log.info("Initiating Gmail OAuth authorization for user id: {}", userId);
        String authUrl = gmailOAuthService.buildAuthorizationUrl(userId);
        return new RedirectView(authUrl);
    }

    @GetMapping("/oauth2/callback")
    public ResponseEntity<Map<String, Object>> handleOAuthCallback(
            @RequestParam("code") String code,
            @RequestParam(value = "state", required = false) String state) {
        if (state == null) {
            throw new IllegalArgumentException("State parameter (userId) is missing from OAuth callback");
        }

        Long userId = Long.parseLong(state);
        log.info("Received OAuth callback code for user id: {}", userId);

        UserGmailToken token = gmailOAuthService.exchangeCodeForTokens(userId, code);

        return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "message", "Gmail OAuth2 authentication successful! Outbound emails can now be dispatched.",
                "userId", userId,
                "tokenId", token.getId(),
                "expiresInSeconds", token.getExpiresInSeconds()
        ));
    }

    @PostMapping("/messages/{messageId}/send")
    public ResponseEntity<OutreachMessageResponseDto> sendOutreachEmail(
            @PathVariable("messageId") Long messageId,
            @RequestParam("userId") Long userId) {
        log.info("Received manual trigger to send outreach message id: {} for user id: {}", messageId, userId);

        OutreachMessage sentMessage = gmailSenderService.sendOutreachEmail(messageId, userId);
        return ResponseEntity.ok(OutreachMessageResponseDto.fromEntity(sentMessage));
    }
}
