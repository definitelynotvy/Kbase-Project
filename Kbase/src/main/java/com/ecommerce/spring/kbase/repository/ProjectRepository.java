package com.ecommerce.spring.kbase.repository;

import com.ecommerce.spring.kbase.model.Project;
import com.ecommerce.spring.kbase.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByOwner(User owner);

    Page<Project> findByIsActiveTrue(Pageable pageDetail);

    Optional<Project> findByIdAndIsActiveTrue(Long id);

    List<Project> findByOwnerAndIsActiveTrue(User owner);

    boolean existsByProjectNameAndOwner(String projectName, User owner);
}

