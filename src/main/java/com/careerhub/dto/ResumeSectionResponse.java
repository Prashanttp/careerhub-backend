package com.careerhub.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeSectionResponse {
    private Long id;
    private String type;
    private Object content;
    private Integer displayOrder;
}
