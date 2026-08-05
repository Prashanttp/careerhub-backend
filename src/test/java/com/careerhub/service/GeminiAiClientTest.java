package com.careerhub.service;

import com.careerhub.exception.ServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeminiAiClientTest {

    @Mock
    private RestClient.Builder restClientBuilder;

    @Mock
    private RestClient restClient;

    private GeminiAiClient geminiAiClient;

    @BeforeEach
    void setUp() {
        when(restClientBuilder.build()).thenReturn(restClient);
    }

    @Test
    void testMissingApiKeyThrowsException() {
        geminiAiClient = new GeminiAiClient(restClientBuilder, "model", "", "http://test/{model}?key={apiKey}");
        assertThrows(ServiceUnavailableException.class, () -> geminiAiClient.generate("prompt"));
    }

    @Test
    void testPlaceholderApiKeyThrowsException() {
        geminiAiClient = new GeminiAiClient(restClientBuilder, "model", "${GEMINI_API_KEY}", "http://test/{model}?key={apiKey}");
        assertThrows(ServiceUnavailableException.class, () -> geminiAiClient.generate("prompt"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testSuccessfulGeneration() {
        geminiAiClient = new GeminiAiClient(restClientBuilder, "model-1.5", "secret-api-key", "http://test/{model}?key={apiKey}");

        Map<String, Object> fakeResponse = Map.of(
                "candidates", List.of(
                        Map.of(
                                "content", Map.of(
                                        "parts", List.of(
                                                Map.of("text", "The AI generated response text")
                                        )
                                )
                        )
                )
        );

        RestClient.RequestBodyUriSpec requestBodyUriSpec = mock(RestClient.RequestBodyUriSpec.class);
        RestClient.RequestBodySpec requestBodySpec = mock(RestClient.RequestBodySpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        when(restClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.body(any(Object.class))).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(Map.class)).thenReturn(fakeResponse);

        String result = geminiAiClient.generate("test prompt");
        assertEquals("The AI generated response text", result);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testFailedGenerationPropagatesGeminiApiException() {
        geminiAiClient = new GeminiAiClient(restClientBuilder, "model-2.0", "secret-api-key", "http://test/{model}?key={apiKey}");

        RestClient.RequestBodyUriSpec requestBodyUriSpec = mock(RestClient.RequestBodyUriSpec.class);
        RestClient.RequestBodySpec requestBodySpec = mock(RestClient.RequestBodySpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        when(restClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.body(any(Object.class))).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);

        org.springframework.web.client.RestClientResponseException exception = 
                new org.springframework.web.client.HttpClientErrorException(
                        org.springframework.http.HttpStatus.NOT_FOUND, 
                        "Not Found", 
                        "{\"error\": \"model retired\"}".getBytes(), 
                        java.nio.charset.StandardCharsets.UTF_8
                );
        when(responseSpec.body(Map.class)).thenThrow(exception);

        com.careerhub.exception.GeminiApiException thrown = assertThrows(
                com.careerhub.exception.GeminiApiException.class, 
                () -> geminiAiClient.generate("test prompt")
        );
        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, thrown.getStatusCode());
        assertTrue(thrown.getMessage().contains("model retired"));
    }

    @Test
    void testFallbackMethod() {
        geminiAiClient = new GeminiAiClient(restClientBuilder, "model", "key", "http://test/{model}?key={apiKey}");
        assertThrows(ServiceUnavailableException.class, () -> 
                geminiAiClient.fallbackGenerate("prompt", new RuntimeException("Timeout exception")));
    }
}
