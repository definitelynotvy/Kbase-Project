package com.ecommerce.spring.kbase.service;

import com.ecommerce.spring.kbase.model.RefreshToken;
import com.ecommerce.spring.kbase.model.User;
import com.ecommerce.spring.kbase.repository.RefreshTokenRepository;
import com.ecommerce.spring.kbase.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    @Value("${jwt.refresh.expiration}")
    private Long refreshTokenExpirationMs;

    /**
     * Creates a new refresh token for a user
     * @param userId - The ID of the user to create token for
     * @return RefreshToken object saved in database
     */
    public RefreshToken createRefreshToken(Long userId) {
        // Find the user by ID, throw exception if not found
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // Create a new refresh token entity
        RefreshToken refreshToken = new RefreshToken();

        // Generate a random UUID as the token string
        refreshToken.setToken(UUID.randomUUID().toString());

        // Set expiration time: current time + configured expiration duration
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenExpirationMs));

        // Associate the token with the user
        refreshToken.setUser(user);

        // Save to database and return
        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Find a refresh token by its token string
     * @param token - The token string to search for
     * @return Optional containing the RefreshToken if found
     */
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

/**
 * Delete existing refresh token for a user (if any exists)
 * This ensures only one refresh token per user at any time
 * @param userId - The ID of the user whose existing token should be deleted
 */
public void deleteExistingTokenForUser(Long userId) {
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    refreshTokenRepository.findByUser(user)
            .ifPresent(refreshTokenRepository::delete);
}

    /**
     * Verify if a refresh token is still valid (not expired)
     * @param token - The refresh token to verify
     * @return The same token if valid
     * @throws RuntimeException if token is expired
     */
    public RefreshToken verifyExpiration(RefreshToken token) {
        // Check if the token's expiry date is before current time
        if (token.getExpiryDate().isBefore(Instant.now())) {
            // Token is expired - delete it from database
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token was expired. Please make a new login request");
        }

        // Token is still valid, return it
        return token;
    }

    /**
     * Logout user by deleting all their refresh tokens
     * @param userId - The ID of the user to logout
     */
    public void logout(Long userId) {
        // Find the user by ID
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // Delete all refresh tokens for this user
        refreshTokenRepository.deleteByUser(user);
    }

    /**
     * Logout user by deleting specific refresh token
     * @param refreshToken - The refresh token string to delete
     */
    public void logoutByToken(String refreshToken) {
        // Find and delete the refresh token if it exists
        refreshTokenRepository.findByToken(refreshToken)
                .ifPresent(refreshTokenRepository::delete);
        // If token not found, we consider it already logged out (idempotent)
    }
}

