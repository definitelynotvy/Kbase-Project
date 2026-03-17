package com.ecommerce.spring.kbase.controller;

import com.ecommerce.spring.kbase.config.AppConstants;
import com.ecommerce.spring.kbase.dto.ProjectDto;
import com.ecommerce.spring.kbase.dto.ProjectResponse;
import com.ecommerce.spring.kbase.model.Project;
import com.ecommerce.spring.kbase.model.ProjectMember;
import com.ecommerce.spring.kbase.model.User;
import com.ecommerce.spring.kbase.security.response.MessageResponse;
import com.ecommerce.spring.kbase.service.ProjectService;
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
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Slf4j
public class ProjectController {

    private final ProjectService projectService;
    private final UserService userService;

    /**
     * Create a new project
     * POST /api/projects
     * Only OWNER and ADMIN can create projects
     */
    @PostMapping
    public ResponseEntity<?> createProject(
            @RequestParam("projectName") String projectName,
            @RequestParam(value = "description", required = false) String description) {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Check if user has permission to create project (only OWNER or ADMIN)
            if (!currentUser.isOwner() && !currentUser.isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new MessageResponse("Access denied - only OWNER or ADMIN can create projects"));
            }

            // Validate project name
            if (projectName == null || projectName.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Project name is required"));
            }

            // Create project
            Project project = projectService.createProject(projectName.trim(), description, currentUser);
            log.info("Project created: {} by user: {}", project.getProjectName(), currentUser.getEmail());

            // Convert to DTO and return



            
            ProjectDto projectDto = new ProjectDto(project);
            return ResponseEntity.status(HttpStatus.CREATED).body(projectDto);

        } catch (Exception e) {
            log.error("Error creating project: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to create project: " + e.getMessage()));
        }
    }

    /**
     * Get all active projects
     * GET /api/projects
     */
    @Operation(
            summary = "Get all active projects",
            description = "Retrieve a paginated list of all active projects with sorting options"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Projects retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    @GetMapping
    public ResponseEntity<ProjectResponse> getAllProjects(
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_PROJECT_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder
    ) {
        try {
            ProjectResponse projects = projectService.getAllActiveProjects(pageNumber, pageSize, sortBy, sortOrder);
            return ResponseEntity.ok(projects);

        } catch (Exception e) {
            log.error("Error getting all projects: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get project by ID
     * GET /api/projects/{projectId}
     */
    @GetMapping("/{projectId}")
    public ResponseEntity<?> getProjectById(@PathVariable Long projectId) {
        try {
            Optional<ProjectDto> projectOpt = projectService.getProjectByIdDetailed(projectId);
            if (projectOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Project not found"));
            }

            return ResponseEntity.ok(projectOpt.get());

        } catch (Exception e) {
            log.error("Error getting project: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to get project"));
        }
    }



    /**
     * Get all projects owned by current user
     * GET /api/projects/my-projects
     */
    @GetMapping("/my-projects")
    public ResponseEntity<?> getMyProjects() {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            List<Project> projects = projectService.getUserProjects(currentUser);
            return ResponseEntity.ok(projects);

        } catch (Exception e) {
            log.error("Error getting user projects: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to get user projects"));
        }
    }

    /**
     * Update project
     * PUT /api/projects/{projectId}
     * Only project owner or admin can update
     */
    @PutMapping("/{projectId}")
    public ResponseEntity<?> updateProject(
            @PathVariable Long projectId,
            @RequestParam(value = "projectName", required = false) String projectName,
            @RequestParam(value = "description", required = false) String description) {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Update project (service layer handles authorization)
            Project updatedProject = projectService.updateProject(projectId, projectName, description, currentUser);
            log.info("Project updated: {} by user: {}", updatedProject.getProjectName(), currentUser.getEmail());

            return ResponseEntity.ok(updatedProject);

        } catch (RuntimeException e) {
            log.error("Error updating project: {}", e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error updating project: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to update project"));
        }
    }

    /**
     * Delete project (soft delete)
     * DELETE /api/projects/{projectId}
     * Only project owner or admin can delete
     */
    @Operation(
            summary = "Delete a project",
            description = "Soft delete a project (mark as inactive). Only the project owner or admin can delete."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Project deleted successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied - Only project owner or admin can delete",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "Project not found",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    @DeleteMapping("/{projectId}")
    public ResponseEntity<?> deleteProject(@PathVariable Long projectId) {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }
//
            // Delete project (service layer handles authorization)
            projectService.deleteProject(projectId, currentUser);
            log.info("Project deleted (soft delete): {} by user: {}", projectId, currentUser.getEmail());

            return ResponseEntity.ok(new MessageResponse("Project deleted successfully"));

        } catch (RuntimeException e) {
            log.error("Error deleting project: {}", e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error deleting project: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to delete project"));
        }
    }

    /**
     * Add a member to a project
     * POST /api/projects/{projectId}/members
     * Only project owner or admin can add members
     */
    @PostMapping("/{projectId}/members")
    public ResponseEntity<?> addMemberToProject(
            @PathVariable Long projectId,
            @RequestParam("userId") Long userId,
            @RequestParam(value = "role", defaultValue = "MEMBER") String role) {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Validate role
            ProjectMember.ProjectRole projectRole;
            try {
                projectRole = ProjectMember.ProjectRole.valueOf(role.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Invalid role. Must be OWNER or MEMBER"));
            }

            // Add member to project
            ProjectMember newMember = projectService.addMemberToProject(projectId, userId, projectRole, currentUser);

            log.info("Member added to project {} by user: {}", projectId, currentUser.getEmail());
            return ResponseEntity.ok(new MessageResponse("Member added successfully"));

        } catch (RuntimeException e) {
            log.error("Error adding member to project: {}", e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(e.getMessage()));
            }
            if (e.getMessage().contains("Access denied") || e.getMessage().contains("already a member")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new MessageResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to add member to project"));
        }
    }

    /**
     * Remove a member from a project
     * DELETE /api/projects/{projectId}/members/{userId}
     * Only project owner or admin can remove members
     */
    @DeleteMapping("/{projectId}/members/{userId}")
    public ResponseEntity<?> removeMemberFromProject(
            @PathVariable Long projectId,
            @PathVariable Long userId) {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Remove member from project
            projectService.removeMemberFromProject(projectId, userId, currentUser);

            log.info("Member removed from project {} by user: {}", projectId, currentUser.getEmail());
            return ResponseEntity.ok(new MessageResponse("Member removed successfully"));

        } catch (RuntimeException e) {
            log.error("Error removing member from project: {}", e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(e.getMessage()));
            }//
            if (e.getMessage().contains("Access denied") || e.getMessage().contains("Cannot remove")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new MessageResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to remove member from project"));
        }
    }

    /**
     * Update member role in a project
     * PUT /api/projects/{projectId}/members/{userId}/role
     * Only project owner or admin can update member roles
     */
    @PutMapping("/{projectId}/members/{userId}/role")
    public ResponseEntity<?> updateMemberRole(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            @RequestParam("role") String role) {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();



            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Validate role
            ProjectMember.ProjectRole newRole;
            try {
                newRole = ProjectMember.ProjectRole.valueOf(role.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Invalid role. Must be OWNER or MEMBER"));
            }

            // Update member role
            ProjectMember updatedMember = projectService.updateMemberRole(projectId, userId, newRole, currentUser);

            log.info("Member role updated in project {} by user: {}", projectId, currentUser.getEmail());
            return ResponseEntity.ok(new MessageResponse("Member role updated successfully"));

        } catch (RuntimeException e) {
            log.error("Error updating member role: {}", e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(e.getMessage()));
            }
            if (e.getMessage().contains("Access denied") || e.getMessage().contains("Cannot change")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new MessageResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to update member role"));
        }
    }

    /**
     * Get all members of a project
     * GET /api/projects/{projectId}/members
     * Only project members or admin can view member list
     */
    @GetMapping("/{projectId}/members")
    public ResponseEntity<?> getProjectMembers(@PathVariable Long projectId) {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Get project members
            List<ProjectMember> members = projectService.getProjectMembers(projectId, currentUser);

            return ResponseEntity.ok(members);

        } catch (RuntimeException e) {
            log.error("Error getting project members: {}", e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(e.getMessage()));
            }
            if (e.getMessage().contains("Access denied")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new MessageResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to get project members"));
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
