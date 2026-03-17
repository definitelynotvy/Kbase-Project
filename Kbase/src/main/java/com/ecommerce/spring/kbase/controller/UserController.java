package com.ecommerce.spring.kbase.controller;

import com.ecommerce.spring.kbase.model.Role;
import com.ecommerce.spring.kbase.model.User;
import com.ecommerce.spring.kbase.security.response.MessageResponse;
import com.ecommerce.spring.kbase.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    /**
     * Get current user's profile
     * GET /api/users/me
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUserProfile() {
        try {
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            return ResponseEntity.ok(currentUser);

        } catch (Exception e) {
            log.error("Error getting user profile: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to get user profile"));
        }
    }

    /**
     * Get all users (Admin only)
     * GET /api/users
     */
    @GetMapping
    public ResponseEntity<?> getAllUsers() {
        try {
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Only admin can view all users
            if (!currentUser.isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new MessageResponse("Access denied - Admin only"));
            }

            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok(users);

        } catch (Exception e) {
            log.error("Error getting all users: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to get users"));
        }
    }

    /**
     * Get user by ID
     * GET /api/users/{userId}
     */
    @GetMapping("/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable Long userId) {
        try {
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            Optional<User> userOpt = userService.getUserById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("User not found"));
            }

            return ResponseEntity.ok(userOpt.get());

        } catch (Exception e) {
            log.error("Error getting user: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to get user"));
        }
    }

    /**
     * Search users by email (partial matching)
     * GET /api/users/search?email={email}
     */
    @Operation(
            summary = "Search users by email",
            description = "Search for users by partial email matching. Returns only active users. Useful for adding users to projects."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Users found",
                    content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "Invalid search query",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    @GetMapping("/search")
    public ResponseEntity<?> searchUsersByEmail(@RequestParam("email") String email) {
        try {
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Validate search query
            if (email == null || email.trim().isEmpty() || email.trim().length() < 2) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Email search query must be at least 2 characters"));
            }

            List<User> users = userService.searchUsersByEmail(email);
            log.info("Found {} users matching email pattern: {}", users.size(), email);

            return ResponseEntity.ok(users);

        } catch (Exception e) {
            log.error("Error searching users by email: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to search users"));
        }
    }

    /**
     * Update user profile
     * PUT /api/users/me
     */
    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(
            @RequestParam(value = "fullName", required = false) String fullName,
            @RequestParam(value = "email", required = false) String email) {
        try {
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            User updatedUser = userService.updateUserProfile(currentUser.getId(), fullName, email);
            log.info("User profile updated: {}", updatedUser.getEmail());

            return ResponseEntity.ok(updatedUser);

        } catch (RuntimeException e) {
            log.error("Error updating profile: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error updating profile: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to update profile"));
        }
    }

//    /**
//     * Change password
//     * POST /api/users/change-password
//     */
//    @PostMapping("/change-password")
//    public ResponseEntity<?> changePassword(
//            @RequestParam("currentPassword") String currentPassword,
//            @RequestParam("newPassword") String newPassword) {
//        try {
//            User currentUser = getCurrentUser();
//            if (currentUser == null) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                        .body(new MessageResponse("User not authenticated"));
//            }
//
//            // Validate password length
//            if (newPassword.length() < 6) {
//                return ResponseEntity.badRequest()
//                        .body(new MessageResponse("New password must be at least 6 characters"));
//            }
//
//            userService.changePassword(currentUser.getId(), currentPassword, newPassword);
//            log.info("Password changed for user: {}", currentUser.getEmail());
//
//            return ResponseEntity.ok(new MessageResponse("Password changed successfully"));
//
//        } catch (RuntimeException e) {
//            log.error("Error changing password: {}", e.getMessage());
//            return ResponseEntity.badRequest()
//                    .body(new MessageResponse(e.getMessage()));
//        } catch (Exception e) {
//            log.error("Unexpected error changing password: {}", e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(new MessageResponse("Failed to change password"));
//        }
//    }

    /**
     * Update user role (Admin only)
     * PUT /api/users/{userId}/role
     */
    @PutMapping("/{userId}/role")
    public ResponseEntity<?> updateUserRole(
            @PathVariable Long userId,
            @RequestParam("role") String roleString) {
        try {
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Only admin can change roles
            if (!currentUser.isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new MessageResponse("Access denied - Admin only"));
            }

            // Parse role
            Role role;
            try {
                role = Role.valueOf(roleString.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Invalid role. Must be USER, OWNER, or ADMIN"));
            }

            User updatedUser = userService.updateUserRole(userId, role);
            log.info("User role updated: {} to {}", updatedUser.getEmail(), role);

            return ResponseEntity.ok(updatedUser);

        } catch (RuntimeException e) {
            log.error("Error updating user role: {}", e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(e.getMessage()));
            }
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error updating user role: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to update user role"));
        }
    }

    /**
     * Deactivate user (Admin only - soft delete)
     * DELETE /api/users/{userId}
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<?> deactivateUser(@PathVariable Long userId) {
        try {
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Only admin can deactivate users
            if (!currentUser.isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new MessageResponse("Access denied - Admin only"));
            }

            // Prevent admin from deactivating themselves
            if (currentUser.getId().equals(userId)) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Cannot deactivate your own account"));
            }

            userService.deactivateUser(userId);
            log.info("User deactivated: {} by admin: {}", userId, currentUser.getEmail());

            return ResponseEntity.ok(new MessageResponse("User deactivated successfully"));

        } catch (RuntimeException e) {
            log.error("Error deactivating user: {}", e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(e.getMessage()));
            }
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error deactivating user: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to deactivate user"));
        }
    }

    /**
     * Reactivate user (Admin only)
     * POST /api/users/{userId}/reactivate
     */
    @Operation(
            summary = "Reactivate a user",
            description = "Reactivate a deactivated user account. Only admin can reactivate users."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User reactivated successfully",
                    content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin only",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    @PostMapping("/{userId}/reactivate")
    public ResponseEntity<?> reactivateUser(@PathVariable Long userId) {
        try {
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Only admin can reactivate users
            if (!currentUser.isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new MessageResponse("Access denied - Admin only"));
            }

            User reactivatedUser = userService.reactivateUser(userId);
            log.info("User reactivated: {} by admin: {}", reactivatedUser.getEmail(), currentUser.getEmail());

            return ResponseEntity.ok(reactivatedUser);

        } catch (RuntimeException e) {
            log.error("Error reactivating user: {}", e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(e.getMessage()));
            }
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error reactivating user: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to reactivate user"));
        }
    }

    /**
     * Get current authenticated user
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() &&
            !authentication.getPrincipal().equals("anonymousUser")) {

            String email = authentication.getName();
            Optional<User> userOpt = userService.findByEmail(email);
            return userOpt.orElse(null);
        }
        return null;
    }
}

