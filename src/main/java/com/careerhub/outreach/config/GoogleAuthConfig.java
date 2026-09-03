package com.careerhub.outreach.config;

import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.GmailScopes;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;

@Configuration
@Getter
public class GoogleAuthConfig {

    @Value("${google.gmail.client-id:your-client-id}")
    private String clientId;

    @Value("${google.gmail.client-secret:your-client-secret}")
    private String clientSecret;

    @Value("${google.gmail.redirect-uri:http://localhost:8080/api/v1/outreach/oauth2/callback}")
    private String redirectUri;

    public static final List<String> SCOPES = Collections.singletonList(GmailScopes.GMAIL_SEND);
    public static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    public HttpTransport getHttpTransport() throws GeneralSecurityException, IOException {
        return GoogleNetHttpTransport.newTrustedTransport();
    }

    public GoogleClientSecrets getClientSecrets() {
        GoogleClientSecrets.Details web = new GoogleClientSecrets.Details();
        web.setClientId(clientId);
        web.setClientSecret(clientSecret);

        GoogleClientSecrets secrets = new GoogleClientSecrets();
        secrets.setWeb(web);
        return secrets;
    }
}
