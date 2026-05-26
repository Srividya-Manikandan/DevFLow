package com.devflow.devflow.service;

import com.devflow.devflow.entity.DeploymentStage;
import com.devflow.devflow.entity.Project;
import com.devflow.devflow.entity.StageStatus;
import com.devflow.devflow.repository.DeploymentStageRepository;
import com.devflow.devflow.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DeploymentStageService - Business Logic Layer for DeploymentStage operations
 *
 * Handles all business logic for managing deployment stages within projects.
 * This service uses both DeploymentStageRepository and ProjectRepository
 * because adding a stage requires first finding the parent project.
 *
 * @Service             → Spring-managed service bean
 * @Slf4j               → Lombok logger (gives us "log" variable)
 * @RequiredArgsConstructor → Constructor injection for all final fields
 * @Transactional       → All methods are wrapped in a database transaction
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class DeploymentStageService {

    /**
     * Both repositories are injected via constructor (Lombok @RequiredArgsConstructor).
     * We need ProjectRepository to verify a project exists before adding a stage to it.
     */
    private final DeploymentStageRepository deploymentStageRepository;
    private final ProjectRepository projectRepository;

    // ─────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────

    /**
     * Adds a new DeploymentStage to an existing Project.
     *
     * Business Rules:
     *   1. The parent project MUST exist (throws error if not found)
     *   2. New stages always start with status = PENDING (set by server)
     *   3. New stages always start with approved = false (set by server)
     *   4. Timestamp is always set by the server (not the client)
     *
     * @param projectId - ID of the project this stage belongs to
     * @param stage     - The stage data received from the Controller
     * @return          - The saved stage with auto-generated id and defaults
     * @throws RuntimeException if the project doesn't exist
     */
    public DeploymentStage addStageToProject(Long projectId, DeploymentStage stage) {
        log.info("Adding stage '{}' to project id: {}", stage.getStageName(), projectId);

        // Step 1: Find the parent project. Throw error if it doesn't exist.
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("Cannot add stage. Project not found with id: {}", projectId);
                    return new RuntimeException("Project not found with id: " + projectId);
                });

        // Step 2: Link the stage to the found project
        stage.setProject(project);

        // Step 3: Always enforce business defaults — don't trust client values
        stage.setStatus(StageStatus.PENDING);   // Always start as PENDING
        stage.setApproved(false);               // Always start as not approved
        stage.setTimestamp(LocalDateTime.now()); // Server sets the timestamp

        // Step 4: Save and return the stage
        DeploymentStage savedStage = deploymentStageRepository.save(stage);
        log.info("Stage '{}' added successfully with id: {}", savedStage.getStageName(), savedStage.getId());

        return savedStage;
    }

    // ─────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────

    /**
     * Retrieves all DeploymentStages across all projects.
     *
     * @return - A list of all stages (empty list if none exist)
     */
    @Transactional(readOnly = true)
    public List<DeploymentStage> getAllStages() {
        log.info("Fetching all deployment stages");
        return deploymentStageRepository.findAll();
    }

    /**
     * Retrieves all DeploymentStages belonging to a specific project.
     *
     * Business Rule: The project must exist before we fetch its stages.
     *
     * @param projectId - ID of the project whose stages to retrieve
     * @return          - A list of stages for that project
     * @throws RuntimeException if the project doesn't exist
     */
    @Transactional(readOnly = true)
    public List<DeploymentStage> getStagesByProject(Long projectId) {
        log.info("Fetching stages for project id: {}", projectId);

        // Verify the project exists first
        if (!projectRepository.existsById(projectId)) {
            log.error("Project not found with id: {}", projectId);
            throw new RuntimeException("Project not found with id: " + projectId);
        }

        return deploymentStageRepository.findByProjectId(projectId);
    }

    /**
     * Retrieves a single DeploymentStage by its ID.
     *
     * @param id - The ID of the stage to find
     * @return   - The found stage
     * @throws RuntimeException if no stage with this ID exists
     */
    @Transactional(readOnly = true)
    public DeploymentStage getStageById(Long id) {
        log.info("Fetching deployment stage with id: {}", id);

        return deploymentStageRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Deployment stage not found with id: {}", id);
                    return new RuntimeException("Deployment stage not found with id: " + id);
                });
    }

    // ─────────────────────────────────────────────
    // UPDATE — Status
    // ─────────────────────────────────────────────

    /**
     * Updates the status of an existing DeploymentStage.
     *
     * Business Rules:
     *   1. Stage must exist (throws error if not found)
     *   2. Timestamp is updated to reflect when the status changed
     *
     * Example: Change stage from PENDING → IN_PROGRESS → SUCCESS
     *
     * @param id        - The ID of the stage to update
     * @param newStatus - The new status value (PENDING, IN_PROGRESS, SUCCESS, FAILED, APPROVED)
     * @return          - The updated stage
     * @throws RuntimeException if the stage doesn't exist
     */
    public DeploymentStage updateStageStatus(Long id, StageStatus newStatus) {
        log.info("Updating status of stage id: {} to {}", id, newStatus);

        // Find the existing stage (throws if not found)
        DeploymentStage stage = deploymentStageRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cannot update status. Stage not found with id: {}", id);
                    return new RuntimeException("Deployment stage not found with id: " + id);
                });

        // Apply the new status and update the timestamp
        stage.setStatus(newStatus);
        stage.setTimestamp(LocalDateTime.now()); // Record when the status changed

        DeploymentStage updatedStage = deploymentStageRepository.save(stage);
        log.info("Stage id: {} status updated to: {}", id, newStatus);

        return updatedStage;
    }

    // ─────────────────────────────────────────────
    // UPDATE — Approve / Reject
    // ─────────────────────────────────────────────

    /**
     * Approves or Rejects a DeploymentStage.
     *
     * Business Rules:
     *   1. Stage must exist (throws error if not found)
     *   2. If approved = true  → automatically set status to APPROVED
     *   3. If approved = false → automatically set status back to PENDING
     *   4. Timestamp is updated to reflect when the approval happened
     *
     * @param id       - The ID of the stage to approve/reject
     * @param approved - true = approve, false = reject
     * @return         - The updated stage with new approval status
     * @throws RuntimeException if the stage doesn't exist
     */
    public DeploymentStage approveOrRejectStage(Long id, Boolean approved) {
        log.info("Setting approval of stage id: {} to: {}", id, approved);

        // Find the existing stage (throws if not found)
        DeploymentStage stage = deploymentStageRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cannot approve/reject. Stage not found with id: {}", id);
                    return new RuntimeException("Deployment stage not found with id: " + id);
                });

        // Apply the approval decision
        stage.setApproved(approved);

        // Business Rule: Sync the status with the approval decision
        if (approved) {
            stage.setStatus(StageStatus.APPROVED);  // Approved → set status to APPROVED
            log.info("Stage id: {} has been APPROVED", id);
        } else {
            stage.setStatus(StageStatus.PENDING);   // Rejected → reset to PENDING
            log.info("Stage id: {} has been REJECTED and reset to PENDING", id);
        }

        // Update the timestamp to record when this decision was made
        stage.setTimestamp(LocalDateTime.now());

        return deploymentStageRepository.save(stage);
    }

    // ─────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────

    /**
     * Deletes a DeploymentStage by its ID.
     *
     * Business Rule: Check if the stage exists before attempting deletion.
     *
     * @param id - The ID of the stage to delete
     * @throws RuntimeException if the stage doesn't exist
     */
    public void deleteStage(Long id) {
        log.info("Deleting deployment stage with id: {}", id);

        // Check existence first to give a meaningful error
        if (!deploymentStageRepository.existsById(id)) {
            log.error("Cannot delete. Stage not found with id: {}", id);
            throw new RuntimeException("Deployment stage not found with id: " + id);
        }

        deploymentStageRepository.deleteById(id);
        log.info("Deployment stage with id: {} deleted successfully", id);
    }
}
