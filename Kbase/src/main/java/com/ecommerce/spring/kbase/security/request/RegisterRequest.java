package com.ecommerce.spring.kbase.security.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Registration request for creating a new user account")
public class RegisterRequest {

    @Schema(description = "User email address", example = "newuser@example.com", required = true)
    private String email;

    @Schema(description = "User password (minimum 6 characters)", example = "securePassword123", required = true)
    private String password;

    @Schema(description = "User's full name", example = "John Doe", required = true)
    private String fullName;
}
