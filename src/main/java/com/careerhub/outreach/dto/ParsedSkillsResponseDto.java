package com.careerhub.outreach.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ParsedSkillsResponseDto {
    private List<String> extractedSkills;
    private List<String> targetTitles;
}
