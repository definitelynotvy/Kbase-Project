package com.ecommerce.spring.kbase.dto;

import com.ecommerce.spring.kbase.model.Project;
import com.ecommerce.spring.kbase.model.ProjectMember;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Project Data Transfer Object with owner and members information")
public class ProjectDto {

    @Schema(description = "Project ID", example = "1")
    private Long id;

    @Schema(description = "Project name", example = "Mobile App Development")
    private String projectName;

    @Schema(description = "Project description", example = "Development of iOS and Android mobile applications")
    private String description;

    @Schema(description = "Whether the project is active", example = "true")
    private Boolean isActive;

    @Schema(description = "Project creation timestamp")
    private Date createdAt;

    @Schema(description = "Last update timestamp")
    private Date updatedAt;

    @Schema(description = "Project owner information")
    private UserSummaryDto owner;

    @Schema(description = "Number of documents in the project")
    private Integer documentCount;

    @Schema(description = "Project members")
    private List<ProjectMemberDto> members;

    // Constructor to convert from Project entity
    public ProjectDto(Project project) {
        this.id = project.getId();
        this.projectName = project.getProjectName();
        this.description = project.getDescription();
        this.isActive = project.getIsActive();
        this.createdAt = project.getCreatedAt();
        this.updatedAt = project.getUpdatedAt();

        // Set owner info
        if (project.getOwner() != null) {
            this.owner = new UserSummaryDto(
                project.getOwner().getId(),
                project.getOwner().getEmail(),
                project.getOwner().getFullName(),
                project.getOwner().getRole()
            );
        }

        // Set document count
        this.documentCount = project.getDocuments() != null ? project.getDocuments().size() : 0;

        // Set members info
        if (project.getProjectMembers() != null) {
            this.members = project.getProjectMembers().stream()
                .filter(ProjectMember::getIsActive)
                .map(member -> new ProjectMemberDto(
                    member.getId(),
                    new UserSummaryDto(
                        member.getUser().getId(),
                        member.getUser().getEmail(),
                        member.getUser().getFullName(),
                        member.getUser().getRole()
                    ),
                    member.getRole(),
                    member.getJoinedAt()
                ))
                .collect(Collectors.toList());
        }
    }

    // Inner DTO classes
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "User summary information")
    public static class UserSummaryDto {
        @Schema(description = "User ID", example = "1")
        private Long id;

        @Schema(description = "User email", example = "user@example.com")
        private String email;

        @Schema(description = "User full name", example = "John Doe")
        private String fullName;

        @Schema(description = "User role", example = "USER")
        private com.ecommerce.spring.kbase.model.Role role;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Project member information")
    public static class ProjectMemberDto {
        @Schema(description = "Project member ID", example = "1")
        private Long id;

        @Schema(description = "Member user information")
        private UserSummaryDto user;

        @Schema(description = "Member role in the project", example = "MEMBER")
        private ProjectMember.ProjectRole role;

        @Schema(description = "Date when the member joined the project")
        private Date joinedAt;
    }
}

