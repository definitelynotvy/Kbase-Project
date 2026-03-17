package com.ecommerce.spring.kbase.service;

import com.ecommerce.spring.kbase.model.Document;
import com.ecommerce.spring.kbase.model.Project;
import com.ecommerce.spring.kbase.model.User;
import com.ecommerce.spring.kbase.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final S3Service s3Service;

    @Value("${s3.bucket.name}")
    private String bucketName;

    /**
     * Upload a document to S3 and save metadata to database
     */
    public Document uploadDocument(MultipartFile file, User uploader, Project project,
                                 String title, String description) {
        try {
            // Validate file
            if (file.isEmpty()) {
                throw new RuntimeException("File is empty");
            }

            // Generate unique file name to avoid conflicts
            String originalFileName = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFileName);
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
            String s3Key = "documents/" + uploader.getId() + "/" + uniqueFileName;

            // Upload to S3
            String uploadResult = s3Service.uploadFile(bucketName, s3Key, file.getInputStream());
            log.info("File uploaded to S3: {}", uploadResult);

            // Create document entity
            Document document = new Document();
            document.setProject(project);
            document.setUploader(uploader);
            document.setTitle(title != null ? title : originalFileName);
            document.setFileName(originalFileName);
            document.setFileType(fileExtension);
            document.setFileSize(file.getSize());
            document.setStoragePath(s3Key);
            document.setMimeType(file.getContentType());
            document.setDescription(description);
            document.setIsActive(true);

            // Save to database
            Document savedDocument = documentRepository.save(document);
            log.info("Document metadata saved to database with ID: {}", savedDocument.getId());

            return savedDocument;

        } catch (IOException e) {
            log.error("Error uploading file: {}", e.getMessage());
            throw new RuntimeException("Failed to upload file: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during file upload: {}", e.getMessage());
            throw new RuntimeException("Failed to upload file: " + e.getMessage());
        }
    }

    /**
     * Download a document from S3
     */
    public byte[] downloadDocument(Long documentId, User user) {
        // Find document by ID
        Document document = documentRepository.findByIdAndIsActiveTrue(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Check if user has access to this document
        if (!document.hasAccess(user)) {
            throw new RuntimeException("Access denied to this document");
        }

        try {
            // Download from S3
            var response = s3Service.downloadFile(bucketName, document.getStoragePath());
            log.info("Document downloaded: {}", document.getFileName());
            return response.asByteArray();

        } catch (Exception e) {
            log.error("Error downloading file: {}", e.getMessage());
            throw new RuntimeException("Failed to download file: " + e.getMessage());
        }
    }

    /**
     * Get document by ID
     */
    public Optional<Document> getDocument(Long documentId) {
        return documentRepository.findByIdAndIsActiveTrue(documentId);
    }

    /**
     * Get all documents uploaded by a user
     */
    public List<Document> getUserDocuments(User user) {
        return documentRepository.findByUploader(user);
    }

    /**
     * Get all documents for a project
     */
    public List<Document> getProjectDocuments(Project project) {
        return documentRepository.findByProjectAndIsActiveTrue(project);
    }

    /**
     * Delete a document (soft delete)
     * Only changes the document status to inactive without deleting from S3
     */
    public void deleteDocument(Long documentId, User user) {
        Document document = documentRepository.findByIdAndIsActiveTrue(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Check if user has permission to delete this document
        // Only document uploader, project owner, or admin can delete
        if (!document.isUploadedBy(user) && !user.isAdmin()) {
            if (document.belongsToProject() && !document.getProject().isOwnedBy(user)) {
                throw new RuntimeException("Access denied - you don't have permission to delete this document");
            } else if (document.isPersonalFile()) {
                throw new RuntimeException("Access denied - you can only delete your own documents");
            }
        }

        try {
            // Soft delete in database - only change status
            document.setIsActive(false);
            documentRepository.save(document);

            log.info("Document soft deleted (status changed): {}", document.getFileName());

        } catch (Exception e) {
            log.error("Error deleting document: {}", e.getMessage());
            throw new RuntimeException("Failed to delete document: " + e.getMessage());
        }
    }

    /**
     * Get file extension from filename
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf('.') == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.'));
    }


    /**
     * Get all active documents
     */
    public List<Document> getAllActiveDocuments() {
        return documentRepository.findByIsActiveTrue();
    }
}
