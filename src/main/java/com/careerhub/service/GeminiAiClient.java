package com.careerhub.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import com.careerhub.exception.ServiceUnavailableException;
import com.careerhub.exception.GeminiApiException;

import java.util.List;
import java.util.Map;

@Service
public class GeminiAiClient implements AiClient {

    private final RestClient restClient;
    private final String model;
    private final String apiKey;
    private final String urlTemplate;

    public GeminiAiClient(
            RestClient.Builder restClientBuilder,
            @Value("${ai.gemini.model}") String model,
            @Value("${ai.gemini.api-key:}") String apiKey,
            @Value("${ai.gemini.url}") String urlTemplate) {
        this.restClient = restClientBuilder.build();
        this.model = model;
        this.apiKey = apiKey;
        this.urlTemplate = urlTemplate;
    }

    @Override
    @Cacheable(value = "aiResponses", key = "#prompt", unless = "#result == null or #result.trim().isEmpty()")
    @CircuitBreaker(name = "geminiClient", fallbackMethod = "fallbackGenerate")
    @Retry(name = "geminiClient")
    public String generate(String prompt) {
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.contains("GEMINI_API_KEY")) {
            throw new ServiceUnavailableException("Gemini API key is not configured");
        }

        String url = urlTemplate.replace("{model}", model).replace("{apiKey}", apiKey);

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                )
        );

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (response == null || !response.containsKey("candidates")) {
                throw new ServiceUnavailableException("Invalid response format from Gemini API");
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new ServiceUnavailableException("No candidates returned from Gemini API");
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> firstCandidate = candidates.get(0);
            @SuppressWarnings("unchecked")
            Map<String, Object> content = (Map<String, Object>) firstCandidate.get("content");
            if (content == null || !content.containsKey("parts")) {
                throw new ServiceUnavailableException("No content parts found in response from Gemini API");
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
            if (parts == null || parts.isEmpty()) {
                throw new ServiceUnavailableException("No parts in content from Gemini API");
            }

            return (String) parts.get(0).get("text");
        } catch (RestClientResponseException ex) {
            throw new GeminiApiException(ex.getStatusCode(), "Gemini API failed with status " + ex.getStatusCode() + ": " + ex.getResponseBodyAsString());
        } catch (GeminiApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ServiceUnavailableException("Gemini service error: " + ex.getMessage());
        }
    }

    public String fallbackGenerate(String prompt, Throwable t) {
        if (t instanceof GeminiApiException) {
            throw (GeminiApiException) t;
        }
        if (t.getCause() instanceof GeminiApiException) {
            throw (GeminiApiException) t.getCause();
        }
        throw new ServiceUnavailableException("AI Service is currently unavailable: " + t.getMessage());
    }
}
