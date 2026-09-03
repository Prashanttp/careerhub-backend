package com.careerhub.outreach.dto;

import com.careerhub.outreach.entity.CandidateOutreachProfile;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateProfileResponseDto {

    private Long id;
    private Long userId;
    private String rawResumeText;
    private List<String> extractedSkills;
    private List<String> targetTitles;
    private String resumeFilePath;
    private Instant createdAt;
    private Instant updatedAt;

    public static CandidateProfileResponseDto fromEntity(CandidateOutreachProfile profile) {
        return CandidateProfileResponseDto.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .rawResumeText(profile.getRawResumeText())
                .extractedSkills(profile.getExtractedSkills())
                .targetTitles(profile.getTargetTitles())
                .resumeFilePath(profile.getResumeFilePath())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}
