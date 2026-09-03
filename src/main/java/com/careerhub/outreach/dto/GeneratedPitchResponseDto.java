package com.careerhub.outreach.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeneratedPitchResponseDto {
    private Double matchScore;
    private String whyMatch;
    private String emailSubject;
    private String emailBodyHtml;
}
