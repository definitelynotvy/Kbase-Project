package com.ecommerce.spring.kbase.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Document metadata response")
public class DocumentResponseDto {

    @Schema(description = "Document ID", example = "1")
    private Long id;

    @Schema(description = "Associated project ID (null for personal documents)", example = "1")
    private Long projectId;

    @Schema(description = "ID of user who uploaded the document", example = "1")
    private Long uploadedBy;

    @Schema(description = "Document title", example = "Project Requirements")
    private String title;

    @Schema(description = "Original file name", example = "requirements.pdf")
    private String fileName;

    @Schema(description = "File extension/type", example = "pdf")
    private String fileType;

    @Schema(description = "File size in bytes", example = "1048576")
    private Long fileSize;

    @Schema(description = "MIME type of the file", example = "application/pdf")
    private String mimeType;

    @Schema(description = "Document description", example = "Project requirements and specifications")
    private String description;

    @Schema(description = "Document creation timestamp")
    private Date createdAt;

    @Schema(description = "Document last update timestamp")
    private Date updatedAt;
}
