package com.ecommerce.spring.kbase.controller;

import com.ecommerce.spring.kbase.dto.DocumentResponseDto;
import com.ecommerce.spring.kbase.model.Document;
import com.ecommerce.spring.kbase.model.Project;
import com.ecommerce.spring.kbase.model.User;
import com.ecommerce.spring.kbase.security.response.MessageResponse;
import com.ecommerce.spring.kbase.service.DocumentService;
import com.ecommerce.spring.kbase.service.ProjectService;
import com.ecommerce.spring.kbase.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Documents", description = "Document management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class DocumentController {

    private final DocumentService documentService;
    private final ProjectService projectService;
    private final UserService userService;

    /**
     * Upload a new document
     * POST /api/documents/upload
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "projectId", required = false) Long projectId,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "description", required = false) String description) {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Please select a file to upload"));
            }

            // Check file size (limit to 10MB as per application.properties)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("File size exceeds maximum allowed size of 10MB"));
            }

            // Get project if projectId is provided
            Project project = null;
            if (projectId != null) {
                project = projectService.getProjectById(projectId)
                        .orElseThrow(() -> new RuntimeException("Project not found"));
            }

            // Upload document
            Document document = documentService.uploadDocument(
                    file, currentUser, project, title, description);

            // Convert to DTO
            DocumentResponseDto responseDto = convertToDto(document);

            return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);

        } catch (Exception e) {
            log.error("Error uploading document: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to upload document: " + e.getMessage()));
        }
    }

    /**
     * Download a document by ID
     * GET /api/documents/{documentId}/download
     */
    @GetMapping("/{documentId}/download")
    public ResponseEntity<?> downloadDocument(@PathVariable Long documentId) {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            // Get document metadata first
            Optional<Document> documentOpt = documentService.getDocument(documentId);
            if (documentOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Document document = documentOpt.get();

            // Download file content
            byte[] fileContent = documentService.downloadDocument(documentId, currentUser);

            // Create resource from byte array
            Resource resource = new ByteArrayResource(fileContent);

            // Set headers for file download
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + document.getFileName() + "\"");
            headers.add(HttpHeaders.CONTENT_TYPE,
                document.getMimeType() != null ? document.getMimeType() : MediaType.APPLICATION_OCTET_STREAM_VALUE);

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(fileContent.length)
                    .body(resource);

        } catch (RuntimeException e) {
            log.error("Error downloading document: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error downloading document: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to download document"));
        }
    }

    /**
     * Get document metadata by ID
     * GET /api/documents/{documentId}
     */
    @GetMapping("/{documentId}")
    public ResponseEntity<?> getDocument(@PathVariable Long documentId) {
        try {
            Optional<Document> documentOpt = documentService.getDocument(documentId);
            if (documentOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            DocumentResponseDto responseDto = convertToDto(documentOpt.get());
            return ResponseEntity.ok(responseDto);

        } catch (Exception e) {
            log.error("Error getting document: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to get document"));
        }
    }

    /**
     * Get all documents uploaded by current user
     * GET /api/documents/my-documents
     */
    @GetMapping("/my-documents")
    public ResponseEntity<?> getMyDocuments() {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            List<Document> documents = documentService.getUserDocuments(currentUser);
            List<DocumentResponseDto> responseDtos = documents.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(responseDtos);

        } catch (Exception e) {
            log.error("Error getting user documents: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to get documents"));
        }
    }

    /**
     * Get all documents for a specific project
     * GET /api/documents/project/{projectId}
     */
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getProjectDocuments(@PathVariable Long projectId) {
        try {
            // Get project
            Project project = projectService.getProjectById(projectId)
                    .orElseThrow(() -> new RuntimeException("Project not found"));

            List<Document> documents = documentService.getProjectDocuments(project);
            List<DocumentResponseDto> responseDtos = documents.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(responseDtos);

        } catch (Exception e) {
            log.error("Error getting project documents: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to get project documents"));
        }
    }

    /**
     * Get all active documents (admin only)
     * GET /api/documents/all
     */
    @Operation(
            summary = "Get all active documents",
            description = "Retrieve all active documents in the system (Admin only)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Documents retrieved successfully"),
            @ApiResponse(responseCode = "500", description = "Failed to get documents",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    @GetMapping("/all")
    public ResponseEntity<?> getAllDocuments() {
        try {
            // TODO: Add role-based access control (admin only)
            List<Document> documents = documentService.getAllActiveDocuments();
            List<DocumentResponseDto> responseDtos = documents.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(responseDtos);

        } catch (Exception e) {
            log.error("Error getting all documents: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to get documents"));
        }
    }

    /**
     * Delete a document
     * DELETE /api/documents/{documentId}
     */
    @Operation(
            summary = "Delete a document",
            description = "Soft delete a document (mark as inactive). Only the document owner or admin can delete."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document deleted successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "User not authenticated",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "500", description = "Failed to delete document",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    @DeleteMapping("/{documentId}")
    public ResponseEntity<?> deleteDocument(@PathVariable Long documentId) {
        try {
            // Get current authenticated user
            User currentUser = getCurrentUser();
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("User not authenticated"));
            }

            documentService.deleteDocument(documentId, currentUser);
            return ResponseEntity.ok(new MessageResponse("Document deleted successfully"));

        } catch (RuntimeException e) {
            log.error("Error deleting document: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error deleting document: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Failed to delete document"));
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

    /**
     * Convert Document entity to DTO
     */
    private DocumentResponseDto convertToDto(Document document) {
        DocumentResponseDto dto = new DocumentResponseDto();
        BeanUtils.copyProperties(document, dto);
        return dto;
    }
}
