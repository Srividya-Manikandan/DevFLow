package com.devflow.devflow.service;

import com.devflow.devflow.entity.Project;
import com.devflow.devflow.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ProjectService - Business Logic Layer for Project operations
 *
 * This class sits between the Controller and the Repository.
 * It handles all business logic related to Projects.
 *
 * @Service     → Marks this as a Spring-managed Service bean.
 *               Spring will automatically create an instance of this class
 *               and make it available for injection wherever needed.
 *
 * @Slf4j       → Lombok annotation that creates a logger automatically.
 *               Gives us a "log" variable to write log messages.
 *               e.g., log.info("..."), log.error("...")
 *
 * @RequiredArgsConstructor → Lombok generates a constructor for all
 *               "final" fields. This is the recommended way to do
 *               Dependency Injection in Spring (constructor injection).
 *
 * @Transactional → Ensures that database operations are wrapped in a
 *               transaction. If anything fails, all changes are rolled back.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    /**
     * Spring automatically injects the ProjectRepository here.
     * "final" + @RequiredArgsConstructor = constructor injection (best practice).
     */
    private final ProjectRepository projectRepository;

    // ─────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────

    /**
     * Creates a new Project and saves it to the database.
     *
     * Business Rule: createdAt is always set by the server (not the user).
     *
     * @param project - The project data received from the Controller
     * @return        - The saved project (now includes auto-generated id and createdAt)
     */
    public Project createProject(Project project) {
        log.info("Creating new project with name: {}", project.getProjectName());

        // Always set the creation timestamp on the server side
        // We never trust the client to provide this value
        project.setCreatedAt(LocalDateTime.now());

        Project savedProject = projectRepository.save(project);
        log.info("Project created successfully with id: {}", savedProject.getId());

        return savedProject;
    }

    // ─────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────

    /**
     * Retrieves all Projects from the database.
     *
     * @Transactional(readOnly = true) → Optimizes performance for read-only operations.
     *                                   No write lock is acquired, which is faster.
     *
     * @return - A list of all projects (empty list if none exist)
     */
    @Transactional(readOnly = true)
    public List<Project> getAllProjects() {
        log.info("Fetching all projects");
        return projectRepository.findAll();
    }

    /**
     * Retrieves a single Project by its ID.
     *
     * Business Rule: If the project doesn't exist, throw a clear error.
     *
     * findById() returns an Optional<Project> — meaning it might or might not
     * contain a value. We use orElseThrow() to either get the value OR throw
     * an exception if it's empty.
     *
     * @param id - The ID of the project to find
     * @return   - The found project
     * @throws RuntimeException if no project with this ID exists
     */
    @Transactional(readOnly = true)
    public Project getProjectById(Long id) {
        log.info("Fetching project with id: {}", id);

        return projectRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Project not found with id: {}", id);
                    return new RuntimeException("Project not found with id: " + id);
                });
    }

    // ─────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────

    /**
     * Deletes a Project by its ID.
     *
     * Business Rule: First check if the project exists before trying to delete.
     * If it doesn't exist, throw a clear error message.
     *
     * Note: Because we used CascadeType.ALL and orphanRemoval = true in Project.java,
     *       deleting a project will AUTOMATICALLY delete all its DeploymentStages too!
     *
     * @param id - The ID of the project to delete
     * @throws RuntimeException if no project with this ID exists
     */
    public void deleteProject(Long id) {
        log.info("Deleting project with id: {}", id);

        // Check if project exists before deleting
        if (!projectRepository.existsById(id)) {
            log.error("Cannot delete. Project not found with id: {}", id);
            throw new RuntimeException("Project not found with id: " + id);
        }

        projectRepository.deleteById(id);
        log.info("Project with id: {} deleted successfully", id);
    }
}
