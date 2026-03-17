package com.ecommerce.spring.kbase.service;

import com.ecommerce.spring.kbase.dto.ProjectDto;
import com.ecommerce.spring.kbase.dto.ProjectResponse;
import com.ecommerce.spring.kbase.model.Project;
import com.ecommerce.spring.kbase.model.User;
import com.ecommerce.spring.kbase.model.ProjectMember;
import com.ecommerce.spring.kbase.repository.ProjectRepository;
import com.ecommerce.spring.kbase.repository.ProjectMemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserService userService;

    /**
     * Get project by ID
     */
    public Optional<Project> getProjectById(Long projectId) {
        return projectRepository.findByIdAndIsActiveTrue(projectId);
    }

    /**
     * Get project by ID with detailed information (DTO)
     */
    public Optional<ProjectDto> getProjectByIdDetailed(Long projectId) {
        Optional<Project> projectOpt = projectRepository.findByIdAndIsActiveTrue(projectId);
        return projectOpt.map(ProjectDto::new);
    }

    /**
     * Get all projects owned by a user
     */
    public List<Project> getUserProjects(User user) {
        return projectRepository.findByOwnerAndIsActiveTrue(user);
    }

    /**
     * Get all active projects
     */
    public ProjectResponse getAllActiveProjects(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        Sort sortByandOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetail= PageRequest.of(pageNumber, pageSize, sortByandOrder);

        Page<Project> projectPage = projectRepository.findByIsActiveTrue(pageDetail);

        // Convert Project entities to ProjectDto
        List<ProjectDto> projectDtos = projectPage.getContent().stream()
                .map(ProjectDto::new)
                .collect(Collectors.toList());

        ProjectResponse projectResponse = new ProjectResponse();
        projectResponse.setContent(projectDtos);
        projectResponse.setPageNumber(projectPage.getNumber());
        projectResponse.setPageSize(projectPage.getSize());
        projectResponse.setTotalElements(projectPage.getTotalElements());
        projectResponse.setTotalPages(projectPage.getTotalPages());
        projectResponse.setLastPage(projectPage.isLast());

        return projectResponse;
    }

    /**
     * Create a new project
     */
    public Project createProject(String projectName, String description, User owner) {
        Project project = new Project();
        project.setProjectName(projectName);
        project.setDescription(description);
        project.setOwner(owner);
        project.setIsActive(true);

        return projectRepository.save(project);
    }

    /**
     * Update project
     */
    public Project updateProject(Long projectId, String projectName, String description, User user) {
        Project project = projectRepository.findByIdAndIsActiveTrue(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // Check if user is the owner or admin
        if (!project.isOwnedBy(user) && !user.isAdmin()) {
            throw new RuntimeException("Access denied - you don't have permission to update this project");
        }

        if (projectName != null) {
            project.setProjectName(projectName);
        }
        if (description != null) {
            project.setDescription(description);
        }

        return projectRepository.save(project);
    }

    /**
     * Delete project (soft delete)
     */
    public void deleteProject(Long projectId, User user) {
        Project project = projectRepository.findByIdAndIsActiveTrue(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // Check if user is the owner or admin
        if (!project.isOwnedBy(user) && !user.isAdmin()) {
            throw new RuntimeException("Access denied - you don't have permission to delete this project");
        }

        project.setIsActive(false);
        projectRepository.save(project);

        log.info("Project soft deleted (status changed): {}", project.getProjectName());
    }

    /**
     * Add a member to a project
     * @param projectId The project ID
     * @param userId The user ID to add
     * @param role The role to assign (MEMBER by default)
     * @param currentUser The user performing the action (for authorization)
     * @return The created ProjectMember
     * @throws RuntimeException if validation fails
     */
    @Transactional
    public ProjectMember addMemberToProject(Long projectId, Long userId, ProjectMember.ProjectRole role, User currentUser) {
        // 1. Fetch and validate project
        Project project = projectRepository.findByIdAndIsActiveTrue(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // 2. Authorization check - only project owner or admin can add members
        if (!project.isOwnedBy(currentUser) && !currentUser.isAdmin()) {
            throw new RuntimeException("Access denied - only project owner or admin can add members");
        }

        // 3. Fetch user to add
        User userToAdd = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 4. Check if user is already a member
        Optional<ProjectMember> existingMember = projectMemberRepository
                .findByProjectAndUserAndIsActiveTrue(project, userToAdd);

        if (existingMember.isPresent()) {
            throw new RuntimeException("User is already a member of this project");
        }

        // 5. Create new project member
        ProjectMember newMember = new ProjectMember();
        newMember.setProject(project);
        newMember.setUser(userToAdd);
        newMember.setRole(role != null ? role : ProjectMember.ProjectRole.MEMBER);
        newMember.setIsActive(true);

        // 6. Save the project member
        ProjectMember savedMember = projectMemberRepository.save(newMember);

        log.info("User {} ({}) added to project {} with role {} by {}",
                userToAdd.getEmail(), userId, projectId, savedMember.getRole(), currentUser.getEmail());

        return savedMember;
    }

    /**
     * Remove a member from a project (soft delete)
     * @param projectId The project ID
     * @param userId The user ID to remove
     * @param currentUser The user performing the action
     */
    @Transactional
    public void removeMemberFromProject(Long projectId, Long userId, User currentUser) {
        // 1. Fetch and validate project
        Project project = projectRepository.findByIdAndIsActiveTrue(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // 2. Authorization check
        if (!project.isOwnedBy(currentUser) && !currentUser.isAdmin()) {
            throw new RuntimeException("Access denied - only project owner or admin can remove members");
        }

        // 3. Cannot remove project owner
        if (project.isOwnedBy(userId)) {
            throw new RuntimeException("Cannot remove project owner");
        }

        // 4. Fetch user to remove
        User userToRemove = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 5. Find and deactivate member
        ProjectMember member = projectMemberRepository
                .findByProjectAndUserAndIsActiveTrue(project, userToRemove)
                .orElseThrow(() -> new RuntimeException("User is not a member of this project"));

        member.setIsActive(false);
        projectMemberRepository.save(member);

        log.info("User {} ({}) removed from project {} by {}",
                userToRemove.getEmail(), userId, projectId, currentUser.getEmail());
    }

    /**
     * Update member role in a project
     * @param projectId The project ID
     * @param userId The user ID whose role to update
     * @param newRole The new role to assign
     * @param currentUser The user performing the action
     */
    @Transactional
    public ProjectMember updateMemberRole(Long projectId, Long userId, ProjectMember.ProjectRole newRole, User currentUser) {
        // 1. Fetch and validate project
        Project project = projectRepository.findByIdAndIsActiveTrue(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // 2. Authorization check
        if (!project.isOwnedBy(currentUser) && !currentUser.isAdmin()) {
            throw new RuntimeException("Access denied - only project owner or admin can update member roles");
        }

        // 3. Cannot change owner's role
        if (project.isOwnedBy(userId)) {
            throw new RuntimeException("Cannot change project owner's role");
        }

        // 4. Fetch user whose role to update
        User userToUpdate = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 5. Find and update member
        ProjectMember member = projectMemberRepository
                .findByProjectAndUserAndIsActiveTrue(project, userToUpdate)
                .orElseThrow(() -> new RuntimeException("User is not a member of this project"));

        member.setRole(newRole);
        ProjectMember updatedMember = projectMemberRepository.save(member);

        log.info("User {} ({}) role updated to {} in project {} by {}",
                userToUpdate.getEmail(), userId, newRole, projectId, currentUser.getEmail());

        return updatedMember;
    }

    /**
     * Get all members of a project
     * @param projectId The project ID
     * @param currentUser The user requesting the information
     * @return List of active project members
     */
    public List<ProjectMember> getProjectMembers(Long projectId, User currentUser) {
        Project project = projectRepository.findByIdAndIsActiveTrue(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // Authorization check - only project members or admin can view member list
        if (!project.hasAccess(currentUser) && !currentUser.isAdmin()) {
            throw new RuntimeException("Access denied - insufficient permissions to view project members");
        }

        return projectMemberRepository.findByProjectAndIsActiveTrue(project);
    }
}
