package com.ecommerce.spring.kbase.controller;

import com.ecommerce.spring.kbase.model.RefreshToken;
import com.ecommerce.spring.kbase.model.User;
import com.ecommerce.spring.kbase.security.JwtUtil;
import com.ecommerce.spring.kbase.security.request.LoginRequest;
import com.ecommerce.spring.kbase.security.request.LogoutRequest;
import com.ecommerce.spring.kbase.security.request.RefreshTokenRequest;
import com.ecommerce.spring.kbase.security.request.RegisterRequest;
import com.ecommerce.spring.kbase.security.response.JwtResponse;
import com.ecommerce.spring.kbase.security.response.MessageResponse;
import com.ecommerce.spring.kbase.service.RefreshTokenService;
import com.ecommerce.spring.kbase.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication and authorization endpoints")
public class AuthController {

    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    /**
     * Register a new user
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@RequestBody RegisterRequest request) {
        try {
            userService.registerUser(request);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new MessageResponse("User registered successfully!"));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    /**
     * Login with email and password
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Authenticate the user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // Load user details
            User user = userService.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Generate JWT access token
            String accessToken = jwtUtil.generateToken(user.getEmail(), user.getRole());

            // Delete any existing refresh token for this user before creating a new one
            // This prevents unique constraint violation and ensures one token per user
            refreshTokenService.deleteExistingTokenForUser(user.getId());
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

            // Build and return response
            JwtResponse response = JwtResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .tokenType("Bearer")
                    .email(user.getEmail())
                    .role(user.getRole())
                    .build();

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Invalid email or password"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("An error occurred: " + e.getMessage()));
        }
    }

    /**
     * Refresh access token using refresh token
     * POST /api/auth/refresh
     */
    @Operation(
            summary = "Refresh access token",
            description = "Generate a new access token using a valid refresh token"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token refreshed successfully",
                    content = @Content(schema = @Schema(implementation = JwtResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            // Find the refresh token
            RefreshToken refreshToken = refreshTokenService.findByToken(request.getRefreshToken())
                    .orElseThrow(() -> new RuntimeException("Refresh token not found"));

            // Verify it's not expired
            refreshToken = refreshTokenService.verifyExpiration(refreshToken);

            // Get user from refresh token
            User user = refreshToken.getUser(); //

            // Generate new access token
            String accessToken = jwtUtil.generateToken(user.getEmail(), user.getRole());

            // Build and return response
            JwtResponse response = JwtResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .tokenType("Bearer")
                    .email(user.getEmail())
                    .role(user.getRole())
                    .build();

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    /**
     * Logout user by invalidating refresh token
     * POST /api/auth/logout
     */
    @Operation(
            summary = "User logout",
            description = "Invalidate the refresh token to logout the user"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logout successful",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(@RequestBody LogoutRequest request) {
        try {
            // Logout by invalidating the specific refresh token
            refreshTokenService.logoutByToken(request.getRefreshToken());

            return ResponseEntity.ok(new MessageResponse("Logout successful"));

        } catch (Exception e) {
            // Check if it's an authorization/forbidden error
            if (e.getMessage() != null && (e.getMessage().contains("forbidden") ||
                e.getMessage().contains("access denied") ||
                e.getMessage().contains("unauthorized"))) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(new MessageResponse("Logout failed: Access denied. Please check your authentication."));
            }

            // For other errors, we consider logout successful for security reasons
            // This prevents information leakage about token validity
            return ResponseEntity.ok(new MessageResponse("Logout successful"));
        }
    }
}
