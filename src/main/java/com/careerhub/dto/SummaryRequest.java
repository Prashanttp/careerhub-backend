package com.careerhub.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SummaryRequest {

    @NotNull(message = "Resume ID is required")
    private Long resumeId;
}
