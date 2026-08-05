package com.careerhub.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulletsRequest {

    @NotBlank(message = "Raw text is required")
    private String rawText;
}
