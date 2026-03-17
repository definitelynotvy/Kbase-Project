package com.ecommerce.spring.kbase.security.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Logout request for invalidating a refresh token")
public class LogoutRequest {

    @Schema(description = "Refresh token to invalidate", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
    private String refreshToken;
}
