package com.careerhub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoverLetterResponse {
    private Long id;
    private String title;
    private String company;
    private String recipient;
    private String body;
    private Long resumeId;
    private String resumeTitle;
    private Instant createdAt;
    private Instant updatedAt;
}
