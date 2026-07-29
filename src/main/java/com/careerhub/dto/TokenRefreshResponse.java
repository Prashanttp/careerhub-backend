package com.careerhub.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenRefreshResponse {

    private String token;
    private String refreshToken;

    @Builder.Default
    private String tokenType = "Bearer";
}
