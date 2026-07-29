package com.careerhub.dto;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeResponse {
    private Long id;
    private String title;
    private Long templateId;
    private String templateName;
    private List<ResumeSectionResponse> sections;
    private Instant createdAt;
    private Instant updatedAt;
}
