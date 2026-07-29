package com.careerhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeSectionRequest {

    @NotBlank(message = "Section type is required")
    private String type;

    @NotNull(message = "Content is required")
    private Object content;

    @NotNull(message = "Display order is required")
    private Integer displayOrder;
}
