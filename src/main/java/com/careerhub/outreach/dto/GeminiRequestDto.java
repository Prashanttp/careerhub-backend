package com.careerhub.outreach.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GeminiRequestDto {

    private List<Content> contents;
    private GenerationConfig generationConfig;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Content {
        private List<Part> parts;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Part {
        private String text;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerationConfig {
        private String responseMimeType;
        private Double temperature;
    }

    public static GeminiRequestDto createJsonPrompt(String textPrompt) {
        return GeminiRequestDto.builder()
                .contents(List.of(
                        Content.builder()
                                .parts(List.of(Part.builder().text(textPrompt).build()))
                                .build()
                ))
                .generationConfig(GenerationConfig.builder()
                        .responseMimeType("application/json")
                        .temperature(0.2)
                        .build())
                .build();
    }
}
