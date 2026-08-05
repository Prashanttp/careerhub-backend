package com.careerhub.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AtsScoreResponse {
    private int matchScore;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;
    private List<String> suggestions;
}
