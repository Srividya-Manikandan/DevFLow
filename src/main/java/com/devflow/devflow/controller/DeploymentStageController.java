package com.devflow.devflow.controller;

import com.devflow.devflow.entity.DeploymentStage;
import com.devflow.devflow.entity.StageStatus;
import com.devflow.devflow.service.DeploymentStageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * DeploymentStageController - REST API Layer for DeploymentStage operations
 *
 * Exposes HTTP endpoints for managing deployment stages within projects.
 *
 * Base URL for all endpoints in this controller: /api/stages
 *
 * Full API List:
 * ─────────────────────────────────────────────────────────────────────
 * POST   /api/stages/project/{projectId}        → Add stage to project
 * GET    /api/stages                            → Get all stages
 * GET    /api/stages/{id}                       → Get stage by ID
 * GET    /api/stages/project/{projectId}        → Get all stages of a project
 * PUT    /api/stages/{id}/status                → Update stage status
 * PUT    /api/stages/{id}/approve               → Approve or reject a stage
 * DELETE /api/stages/{id}                       → Delete a stage
 * ─────────────────────────────────────────────────────────────────────
 *
 * @RestController          → Handles HTTP requests, returns JSON responses
 * @RequestMapping          → Base URL: /api/stages
 * @Slf4j                   → Lombok logger
 * @RequiredArgsConstructor → Constructor injection
 */
@RestController
@RequestMapping("/api/stages")
@Slf4j
@RequiredArgsConstructor
public class DeploymentStageController {

    /**
     * Spring automatically injects the DeploymentStageService here.
     */
    private final DeploymentStageService deploymentStageService;

    // ─────────────────────────────────────────────────────
    // POST /api/stages/project/{projectId}
    // ADD a new DeploymentStage to a Project
    // ─────────────────────────────────────────────────────

    /**
     * Adds a new DeploymentStage to an existing Project.
     *
     * HTTP Method : POST
     * URL         : http://localhost:8080/api/stages/project/1
     * Request Body: JSON with stageName
     * Response    : The created stage (HTTP 201 Created)
     *
     * Example Request Body:
     * {
     *   "stageName": "Build & Compile"
     * }
     *
     * Example Response (201 Created):
     * {
     *   "id": 1,
     *   "stageName": "Build & Compile",
     *   "status": "PENDING",
     *   "approved": false,
     *   "timestamp": "2026-05-26T10:00:00"
     * }
     *
     * Note: You only need to send "stageName" in the request body.
     *       The server automatically sets status=PENDING, approved=false,
     *       timestamp=now(), and links it to the correct project.
     */
    @PostMapping("/project/{projectId}")
    public ResponseEntity<DeploymentStage> addStageToProject(
            @PathVariable Long projectId,
            @RequestBody DeploymentStage stage) {

        log.info("REST request to add stage '{}' to project id: {}",
                stage.getStageName(), projectId);

        DeploymentStage createdStage = deploymentStageService.addStageToProject(projectId, stage);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdStage);
    }

    // ─────────────────────────────────────────────────────
    // GET /api/stages
    // GET all DeploymentStages
    // ─────────────────────────────────────────────────────

    /**
     * Retrieves all DeploymentStages across all projects.
     *
     * HTTP Method : GET
     * URL         : http://localhost:8080/api/stages
     * Request Body: None
     * Response    : List of all stages as JSON (HTTP 200 OK)
     *
     * Example Response (200 OK):
     * [
     *   { "id": 1, "stageName": "Build", "status": "SUCCESS",  "approved": true  },
     *   { "id": 2, "stageName": "Test",  "status": "PENDING",  "approved": false },
     *   { "id": 3, "stageName": "Deploy","status": "PENDING",  "approved": false }
     * ]
     */
    @GetMapping
    public ResponseEntity<List<DeploymentStage>> getAllStages() {
        log.info("REST request to get all deployment stages");
        List<DeploymentStage> stages = deploymentStageService.getAllStages();
        return ResponseEntity.ok(stages);
    }

    // ─────────────────────────────────────────────────────
    // GET /api/stages/{id}
    // GET a single DeploymentStage by ID
    // ─────────────────────────────────────────────────────

    /**
     * Retrieves a single DeploymentStage by its ID.
     *
     * HTTP Method : GET
     * URL         : http://localhost:8080/api/stages/1
     * Request Body: None
     * Response    : The stage with that ID (HTTP 200 OK)
     */
    @GetMapping("/{id}")
    public ResponseEntity<DeploymentStage> getStageById(@PathVariable Long id) {
        log.info("REST request to get stage with id: {}", id);
        DeploymentStage stage = deploymentStageService.getStageById(id);
        return ResponseEntity.ok(stage);
    }

    // ─────────────────────────────────────────────────────
    // GET /api/stages/project/{projectId}
    // GET all DeploymentStages for a specific Project
    // ─────────────────────────────────────────────────────

    /**
     * Retrieves all DeploymentStages belonging to a specific Project.
     *
     * HTTP Method : GET
     * URL         : http://localhost:8080/api/stages/project/1
     * Request Body: None
     * Response    : List of stages for that project (HTTP 200 OK)
     *
     * Example: GET /api/stages/project/1
     * → Returns all stages where project_id = 1
     */
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<DeploymentStage>> getStagesByProject(
            @PathVariable Long projectId) {

        log.info("REST request to get all stages for project id: {}", projectId);
        List<DeploymentStage> stages = deploymentStageService.getStagesByProject(projectId);
        return ResponseEntity.ok(stages);
    }

    // ─────────────────────────────────────────────────────
    // PUT /api/stages/{id}/status?newStatus=IN_PROGRESS
    // UPDATE the status of a DeploymentStage
    // ─────────────────────────────────────────────────────

    /**
     * Updates the status of a DeploymentStage.
     *
     * HTTP Method : PUT
     * URL         : http://localhost:8080/api/stages/1/status?newStatus=IN_PROGRESS
     * Request Body: None
     * Response    : The updated stage (HTTP 200 OK)
     *
     * @RequestParam → Reads a query parameter from the URL
     *   The URL ?newStatus=IN_PROGRESS is read as the newStatus parameter
     *
     * Valid status values: PENDING, IN_PROGRESS, SUCCESS, FAILED, APPROVED
     *
     * Example Calls:
     *   PUT /api/stages/1/status?newStatus=IN_PROGRESS  → Start the stage
     *   PUT /api/stages/1/status?newStatus=SUCCESS      → Mark as successful
     *   PUT /api/stages/1/status?newStatus=FAILED       → Mark as failed
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<DeploymentStage> updateStageStatus(
            @PathVariable Long id,
            @RequestParam StageStatus newStatus) {

        log.info("REST request to update status of stage id: {} to: {}", id, newStatus);
        DeploymentStage updatedStage = deploymentStageService.updateStageStatus(id, newStatus);
        return ResponseEntity.ok(updatedStage);
    }

    // ─────────────────────────────────────────────────────
    // PUT /api/stages/{id}/approve?approved=true
    // APPROVE or REJECT a DeploymentStage
    // ─────────────────────────────────────────────────────

    /**
     * Approves or Rejects a DeploymentStage.
     *
     * HTTP Method : PUT
     * URL         : http://localhost:8080/api/stages/1/approve?approved=true
     * Request Body: None
     * Response    : The updated stage with approval status (HTTP 200 OK)
     *
     * When approved=true  → status becomes APPROVED ✅
     * When approved=false → status resets to PENDING 🔄
     *
     * Example Calls:
     *   PUT /api/stages/1/approve?approved=true   → Approve the stage
     *   PUT /api/stages/1/approve?approved=false  → Reject the stage
     */
    @PutMapping("/{id}/approve")
    public ResponseEntity<DeploymentStage> approveOrRejectStage(
            @PathVariable Long id,
            @RequestParam Boolean approved) {

        log.info("REST request to set approval of stage id: {} to: {}", id, approved);
        DeploymentStage updatedStage = deploymentStageService.approveOrRejectStage(id, approved);
        return ResponseEntity.ok(updatedStage);
    }

    // ─────────────────────────────────────────────────────
    // DELETE /api/stages/{id}
    // DELETE a DeploymentStage
    // ─────────────────────────────────────────────────────

    /**
     * Deletes a DeploymentStage by its ID.
     *
     * HTTP Method : DELETE
     * URL         : http://localhost:8080/api/stages/1
     * Request Body: None
     * Response    : Success message (HTTP 200 OK)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteStage(@PathVariable Long id) {
        log.info("REST request to delete stage with id: {}", id);
        deploymentStageService.deleteStage(id);
        return ResponseEntity.ok("Deployment stage with id " + id + " deleted successfully.");
    }
}
