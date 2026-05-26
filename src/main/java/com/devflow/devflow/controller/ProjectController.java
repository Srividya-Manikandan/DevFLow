package com.devflow.devflow.controller;

import com.devflow.devflow.entity.Project;
import com.devflow.devflow.service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ProjectController - REST API Layer for Project operations
 *
 * Exposes HTTP endpoints that clients (Postman, frontend apps) can call.
 * All responses are automatically converted to JSON by Spring.
 *
 * Base URL for all endpoints in this controller: /api/projects
 *
 * @RestController  → Combination of @Controller + @ResponseBody.
 *                   Tells Spring this class handles HTTP requests AND
 *                   that return values should be written directly as
 *                   JSON in the HTTP response body (not a view/template).
 *
 * @RequestMapping  → Sets the base URL path for ALL methods in this class.
 *                   Every endpoint here starts with "/api/projects"
 *
 * @Slf4j           → Lombok logger
 *
 * @RequiredArgsConstructor → Constructor injection of ProjectService
 */
@RestController
@RequestMapping("/api/projects")
@Slf4j
@RequiredArgsConstructor
public class ProjectController {

    /**
     * Spring automatically injects the ProjectService here.
     */
    private final ProjectService projectService;

    // ─────────────────────────────────────────────────────
    // POST /api/projects
    // CREATE a new Project
    // ─────────────────────────────────────────────────────

    /**
     * Creates a new Project.
     *
     * HTTP Method : POST
     * URL         : http://localhost:8080/api/projects
     * Request Body: JSON with projectName and owner
     * Response    : The created project with id and createdAt (HTTP 201 Created)
     *
     * Example Request Body:
     * {
     *   "projectName": "DevFlow Pipeline",
     *   "owner": "Team Alpha"
     * }
     *
     * Example Response (201 Created):
     * {
     *   "id": 1,
     *   "projectName": "DevFlow Pipeline",
     *   "owner": "Team Alpha",
     *   "createdAt": "2026-05-26T10:00:00"
     * }
     *
     * @RequestBody → Tells Spring to read the HTTP request body and
     *               convert the JSON into a Project object automatically
     *
     * ResponseEntity<Project> → Lets us control both the response body
     *                           AND the HTTP status code
     */
    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody Project project) {
        log.info("REST request to create project: {}", project.getProjectName());
        Project createdProject = projectService.createProject(project);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProject);
    }

    // ─────────────────────────────────────────────────────
    // GET /api/projects
    // GET all Projects
    // ─────────────────────────────────────────────────────

    /**
     * Retrieves all Projects.
     *
     * HTTP Method : GET
     * URL         : http://localhost:8080/api/projects
     * Request Body: None
     * Response    : List of all projects as JSON (HTTP 200 OK)
     *
     * Example Response (200 OK):
     * [
     *   { "id": 1, "projectName": "DevFlow", "owner": "Team A", "createdAt": "..." },
     *   { "id": 2, "projectName": "PayAPI",  "owner": "Team B", "createdAt": "..." }
     * ]
     */
    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects() {
        log.info("REST request to get all projects");
        List<Project> projects = projectService.getAllProjects();
        return ResponseEntity.ok(projects);
    }

    // ─────────────────────────────────────────────────────
    // GET /api/projects/{id}
    // GET a single Project by ID
    // ─────────────────────────────────────────────────────

    /**
     * Retrieves a single Project by its ID.
     *
     * HTTP Method : GET
     * URL         : http://localhost:8080/api/projects/1
     * Request Body: None
     * Response    : The project with that ID (HTTP 200 OK)
     *               OR error message if not found (HTTP 500)
     *
     * @PathVariable → Extracts the {id} value from the URL
     *   e.g., if URL is /api/projects/5 then id = 5
     */
    @GetMapping("/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long id) {
        log.info("REST request to get project with id: {}", id);
        Project project = projectService.getProjectById(id);
        return ResponseEntity.ok(project);
    }

    // ─────────────────────────────────────────────────────
    // DELETE /api/projects/{id}
    // DELETE a Project by ID
    // ─────────────────────────────────────────────────────

    /**
     * Deletes a Project by its ID.
     *
     * HTTP Method : DELETE
     * URL         : http://localhost:8080/api/projects/1
     * Request Body: None
     * Response    : Success message (HTTP 200 OK)
     *               OR error message if not found (HTTP 500)
     *
     * Note: Deleting a project also deletes ALL its DeploymentStages
     *       automatically due to CascadeType.ALL in the Project entity.
     *
     * ResponseEntity<String> → We return a simple text message here,
     *                          not a full object
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProject(@PathVariable Long id) {
        log.info("REST request to delete project with id: {}", id);
        projectService.deleteProject(id);
        return ResponseEntity.ok("Project with id " + id + " deleted successfully.");
    }
}
