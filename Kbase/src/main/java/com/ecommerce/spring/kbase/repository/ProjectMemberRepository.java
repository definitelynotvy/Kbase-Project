package com.ecommerce.spring.kbase.repository;

import com.ecommerce.spring.kbase.model.Project;
import com.ecommerce.spring.kbase.model.ProjectMember;
import com.ecommerce.spring.kbase.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    List<ProjectMember> findByProject(Project project);

    List<ProjectMember> findByUser(User user);

    List<ProjectMember> findByProjectAndIsActiveTrue(Project project);

    List<ProjectMember> findByUserAndIsActiveTrue(User user);

    Optional<ProjectMember> findByProjectAndUser(Project project, User user);

    Optional<ProjectMember> findByProjectAndUserAndIsActiveTrue(Project project, User user);

    boolean existsByProjectAndUser(Project project, User user);
}

