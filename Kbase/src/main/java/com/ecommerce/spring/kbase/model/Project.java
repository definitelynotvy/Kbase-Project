package com.ecommerce.spring.kbase.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "projects")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = {"owner", "documents", "projectMembers"})
@EqualsAndHashCode(exclude = {"owner", "documents", "projectMembers"})
@Schema(description = "Project entity for organizing documents")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Project ID", example = "1")
    private Long id;

    @Column(name = "project_name")
    @Schema(description = "Project name", example = "Mobile App Development")
    private String projectName;

    @Schema(description = "Project description", example = "Development of iOS and Android mobile applications")
    private String description;

    @Column(name = "is_active")
    @Schema(description = "Whether the project is active", example = "true")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    @Schema(description = "Project creation timestamp")
    private Date createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    @Schema(description = "Last update timestamp")
    private Date updatedAt;

    // Many-to-One: Project belongs to one owner (User)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    @JsonIgnore
    @Schema(hidden = true)
    private User owner;

    // One-to-Many: Project has multiple documents
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Schema(hidden = true)
    private List<Document> documents;

    // One-to-Many: Project has multiple members
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Schema(hidden = true)
    private Set<ProjectMember> projectMembers = new HashSet<>();

    // Lifecycle callback to auto-add owner as project member
    @PostPersist
    private void addOwnerAsProjectMember() {
        if (this.owner != null) {
            ProjectMember ownerMember = new ProjectMember();
            ownerMember.setProject(this);
            ownerMember.setUser(this.owner);
            ownerMember.setRole(ProjectMember.ProjectRole.OWNER);
            ownerMember.setIsActive(true);

            this.projectMembers.add(ownerMember);
        }
    }

    // Helper method to manually add owner as member (useful for service layer)
    public void addOwnerAsMember() {
        if (this.owner != null && this.projectMembers == null) {
            this.projectMembers = new HashSet<>();
        }

        if (this.owner != null) {
            // Check if owner is already a member
            boolean ownerExists = this.projectMembers.stream()
                    .anyMatch(member -> member.getUser().getId().equals(this.owner.getId()));

            if (!ownerExists) {
                ProjectMember ownerMember = new ProjectMember();
                ownerMember.setProject(this);
                ownerMember.setUser(this.owner);
                ownerMember.setRole(ProjectMember.ProjectRole.OWNER);
                ownerMember.setIsActive(true);

                this.projectMembers.add(ownerMember);
            }
        }
    }

    // Helper methods for business logic
    public boolean isOwnedBy(User user) {
        return this.owner != null && this.owner.getId().equals(user.getId());
    }

    public boolean isOwnedBy(Long userId) {
        return this.owner != null && this.owner.getId().equals(userId);
    }

    public boolean hasMember(User user) {
        if (this.projectMembers == null) return false;
        return this.projectMembers.stream()
                .anyMatch(member -> member.getUser().getId().equals(user.getId()) && member.getIsActive());
    }

    public boolean hasMember(Long userId) {
        if (this.projectMembers == null) return false;
        return this.projectMembers.stream()
                .anyMatch(member -> member.getUser().getId().equals(userId) && member.getIsActive());
    }

    public boolean hasAccess(User user) {
        return isOwnedBy(user) || hasMember(user) || user.isAdmin();
    }

    public boolean hasAccess(Long userId, User user) {
        return isOwnedBy(userId) || hasMember(userId) || user.isAdmin();
    }

    // Method to add a new member to the project
    public void addMember(User user, ProjectMember.ProjectRole role) {
        if (this.projectMembers == null) {
            this.projectMembers = new HashSet<>();
        }

        // Check if user is already a member
        boolean memberExists = this.projectMembers.stream()
                .anyMatch(member -> member.getUser().getId().equals(user.getId()) && member.getIsActive());

        if (!memberExists) {
            ProjectMember newMember = new ProjectMember();
            newMember.setProject(this);
            newMember.setUser(user);
            newMember.setRole(role);
            newMember.setIsActive(true);

            this.projectMembers.add(newMember);
        }
    }

    // Method to remove a member from the project
    public void removeMember(Long userId) {
        if (this.projectMembers != null) {
            this.projectMembers.removeIf(member ->
                member.getUser().getId().equals(userId) && !member.getUser().getId().equals(this.owner.getId())
            );
        }
    }
}
