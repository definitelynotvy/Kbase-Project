package com.ecommerce.spring.kbase.repository;

import com.ecommerce.spring.kbase.model.Document;
import com.ecommerce.spring.kbase.model.Project;
import com.ecommerce.spring.kbase.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByUploader(User uploader);

    List<Document> findByProject(Project project);

    List<Document> findByProjectAndUploader(Project project, User uploader);

    List<Document> findByIsActiveTrue();

    List<Document> findByProjectAndIsActiveTrue(Project project);

    Optional<Document> findByIdAndIsActiveTrue(Long id);

    List<Document> findByFileTypeAndIsActiveTrue(String fileType);

    boolean existsByFileNameAndUploader(String fileName, User uploader);
}
