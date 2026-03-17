package com.ecommerce.spring.kbase.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;

@Entity
@Table(name = "documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"project", "uploader"})
@EqualsAndHashCode(exclude = {"project", "uploader"})
@Schema(description = "Document entity representing an uploaded file")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "document_id")
    @Schema(description = "Document ID", example = "1")
    private Long id;

    @Column(name = "title")
    @Schema(description = "Document title", example = "Project Requirements")
    private String title;

    @Column(name = "file_name", nullable = false)
    @Schema(description = "Original file name", example = "requirements.pdf")
    private String fileName;

    @Column(name = "file_type", nullable = false, length = 50)
    @Schema(description = "File extension/type", example = "pdf")
    private String fileType;

    @Column(name = "file_size", nullable = false)
    @Schema(description = "File size in bytes", example = "1048576")
    private Long fileSize;

    @Column(name = "storage_path", nullable = false, length = 500)
    @Schema(description = "Storage path in S3", example = "documents/123/file.pdf")
    private String storagePath;

    @Column(name = "mime_type", length = 100)
    @Schema(description = "MIME type", example = "application/pdf")
    private String mimeType;

    @Column(name = "description", columnDefinition = "TEXT")
    @Schema(description = "Document description", example = "Project requirements and specifications")
    private String description;

    @Column(name = "is_active", nullable = false)
    @Schema(description = "Whether the document is active (soft delete)", example = "true")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    @Schema(description = "Creation timestamp")
    private Date createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    @Schema(description = "Last update timestamp")
    private Date updatedAt;

    // Many-to-One: Document belongs to one Project (nullable for personal files)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    @JsonIgnore
    @Schema(hidden = true)
    private Project project;

    // Many-to-One: Document is uploaded by one User
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by", nullable = false)
    @JsonIgnore
    @Schema(hidden = true)
    private User uploader;

    // Helper methods for business logic
    public boolean isUploadedBy(User user) {
        return this.uploader != null && this.uploader.getId().equals(user.getId());
    }

    public boolean isUploadedBy(Long userId) {
        return this.uploader != null && this.uploader.getId().equals(userId);
    }

    public boolean belongsToProject() {
        return this.project != null;
    }

    public boolean isPersonalFile() {
        return this.project == null;
    }

    public boolean hasAccess(User user) {
        // Admin can access everything
        if (user.isAdmin()) {
            return true;
        }

        // File owner can always access
        if (isUploadedBy(user)) {
            return true;
        }

        // If it's a project file, check project access
        if (belongsToProject()) {
            return project.hasAccess(user);
        }

        // Personal files can only be accessed by the uploader
        return false;
    }

    public boolean hasAccess(Long userId, User user) {
        // Admin can access everything
        if (user.isAdmin()) {
            return true;
        }

        // File owner can always access
        if (isUploadedBy(userId)) {
            return true;
        }

        // If it's a project file, check project access
        if (belongsToProject()) {
            return project.hasAccess(userId, user);
        }

        // Personal files can only be accessed by the uploader
        return false;
    }
}
