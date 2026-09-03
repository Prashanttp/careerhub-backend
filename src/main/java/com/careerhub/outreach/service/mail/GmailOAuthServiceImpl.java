package com.careerhub.outreach.service.mail;

import com.careerhub.entity.User;
import com.careerhub.outreach.config.GoogleAuthConfig;
import com.careerhub.outreach.entity.UserGmailToken;
import com.careerhub.outreach.repository.UserGmailTokenRepository;
import com.careerhub.repository.UserRepository;
import com.google.api.client.auth.oauth2.TokenResponse;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeRequestUrl;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.auth.oauth2.GoogleRefreshTokenRequest;
import com.google.api.client.http.HttpTransport;
import com.google.api.services.gmail.Gmail;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class GmailOAuthServiceImpl implements GmailOAuthService {

    private final GoogleAuthConfig authConfig;
    private final UserGmailTokenRepository tokenRepository;
    private final UserRepository userRepository;

    @Override
    public String buildAuthorizationUrl(Long userId) {
        return new GoogleAuthorizationCodeRequestUrl(
                authConfig.getClientId(),
                authConfig.getRedirectUri(),
                GoogleAuthConfig.SCOPES)
                .setAccessType("offline")
                .set("prompt", "consent")
                .setState(String.valueOf(userId))
                .build();
    }

    @Override
    @Transactional
    public UserGmailToken exchangeCodeForTokens(Long userId, String authorizationCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        try {
            HttpTransport httpTransport = authConfig.getHttpTransport();

            TokenResponse tokenResponse = new GoogleAuthorizationCodeTokenRequest(
                    httpTransport,
                    GoogleAuthConfig.JSON_FACTORY,
                    "https://oauth2.googleapis.com/token",
                    authConfig.getClientId(),
                    authConfig.getClientSecret(),
                    authorizationCode,
                    authConfig.getRedirectUri())
                    .execute();

            UserGmailToken token = tokenRepository.findByUserId(userId)
                    .orElseGet(() -> UserGmailToken.builder()
                            .user(user)
                            .build());

            token.setAccessToken(tokenResponse.getAccessToken());
            if (StringUtils.hasText(tokenResponse.getRefreshToken())) {
                token.setRefreshToken(tokenResponse.getRefreshToken());
            }
            token.setTokenType(tokenResponse.getTokenType());
            if (tokenResponse.getExpiresInSeconds() != null) {
                token.setExpiresInSeconds(tokenResponse.getExpiresInSeconds());
                token.setExpirationTime(Instant.now().plusSeconds(tokenResponse.getExpiresInSeconds()));
            }

            UserGmailToken savedToken = tokenRepository.save(token);
            log.info("Successfully stored/updated Gmail OAuth tokens for user id: {}", userId);
            return savedToken;
        } catch (Exception e) {
            log.error("Failed to exchange OAuth authorization code for tokens (User ID: {})", userId, e);
            throw new RuntimeException("Google OAuth token exchange failed", e);
        }
    }

    @Override
    @Transactional
    public Gmail getGmailService(Long userId) {
        UserGmailToken token = tokenRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("No Gmail OAuth tokens found for user id: " + userId + ". Please authenticate via /api/v1/outreach/oauth2/authorize"));

        try {
            HttpTransport httpTransport = authConfig.getHttpTransport();

            // Refresh token if expired or about to expire in 60s
            if (token.isExpired() || (token.getExpirationTime() != null && Instant.now().plusSeconds(60).isAfter(token.getExpirationTime()))) {
                if (StringUtils.hasText(token.getRefreshToken())) {
                    log.info("Gmail access token expired for user {}. Refreshing access token...", userId);
                    TokenResponse refreshResponse = new GoogleRefreshTokenRequest(
                            httpTransport,
                            GoogleAuthConfig.JSON_FACTORY,
                            token.getRefreshToken(),
                            authConfig.getClientId(),
                            authConfig.getClientSecret())
                            .execute();

                    token.setAccessToken(refreshResponse.getAccessToken());
                    if (refreshResponse.getExpiresInSeconds() != null) {
                        token.setExpiresInSeconds(refreshResponse.getExpiresInSeconds());
                        token.setExpirationTime(Instant.now().plusSeconds(refreshResponse.getExpiresInSeconds()));
                    }
                    tokenRepository.save(token);
                    log.info("Successfully refreshed Gmail access token for user id: {}", userId);
                } else {
                    log.warn("Gmail token expired for user {} but no refresh token is available.", userId);
                }
            }

            GoogleCredential credential = new GoogleCredential.Builder()
                    .setTransport(httpTransport)
                    .setJsonFactory(GoogleAuthConfig.JSON_FACTORY)
                    .setClientSecrets(authConfig.getClientId(), authConfig.getClientSecret())
                    .build()
                    .setAccessToken(token.getAccessToken())
                    .setRefreshToken(token.getRefreshToken());

            return new Gmail.Builder(httpTransport, GoogleAuthConfig.JSON_FACTORY, credential)
                    .setApplicationName("CareerHub Outbound Engine")
                    .build();
        } catch (Exception e) {
            log.error("Failed to construct Gmail API service instance for user id: {}", userId, e);
            throw new RuntimeException("Could not initialize Gmail client service", e);
        }
    }
}
