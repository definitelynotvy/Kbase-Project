package com.ecommerce.spring.kbase.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@ToString(exclude = {"ownedProjects", "uploadedDocuments", "projectMemberships"})
@EqualsAndHashCode(exclude = {"ownedProjects", "uploadedDocuments", "projectMemberships"})
@Schema(description = "User entity representing a system user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "User ID", example = "1")
    private Long id;

    @Schema(description = "User email address", example = "user@example.com")
    private String email;

    @JsonIgnore
    @Schema(hidden = true)
    private String password;

    @Column(name = "full_name")
    @Schema(description = "User's full name", example = "John Doe")
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Schema(description = "User role", example = "USER")
    private Role role;

    @Column(name = "is_active")
    @Schema(description = "Whether the user account is active", example = "true")
    private boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at")
    @Schema(description = "Account creation timestamp")
    private Date createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    @Schema(description = "Last update timestamp")
    private Date updatedAt;

    // One-to-Many: User owns multiple projects
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Schema(hidden = true)
    private List<Project> ownedProjects;

    // One-to-Many: User uploads multiple documents
    @OneToMany(mappedBy = "uploader", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Schema(hidden = true)
    private List<Document> uploadedDocuments;

    // Many-to-Many: User can be member of multiple projects
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Schema(hidden = true)
    private Set<ProjectMember> projectMemberships;

    // Helper methods for business logic
    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }

    public boolean isOwner() {
        return this.role == Role.OWNER;
    }

    public boolean isUser() {
        return this.role == Role.USER;
    }
}
