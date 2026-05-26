package com.devflow.devflow.repository;

import com.devflow.devflow.entity.DeploymentStage;
import com.devflow.devflow.entity.StageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DeploymentStageRepository - Data Access Layer for DeploymentStage entity
 *
 * Extends JpaRepository to get free CRUD methods:
 *
 *   save(stage)         → INSERT or UPDATE a stage
 *   findById(id)        → SELECT a stage by its ID
 *   findAll()           → SELECT all stages
 *   deleteById(id)      → DELETE a stage by its ID
 *   existsById(id)      → Check if a stage exists
 *   count()             → Total number of stages
 *
 * JpaRepository<DeploymentStage, Long>
 *   ↑ Entity type                  ↑ Primary Key type
 *
 * @Repository → Marks this as a Spring-managed data access component
 */
@Repository
public interface DeploymentStageRepository extends JpaRepository<DeploymentStage, Long> {

    /**
     * Find all DeploymentStages that belong to a specific Project.
     *
     * Generated SQL:
     *   SELECT * FROM deployment_stages WHERE project_id = ?
     *
     * Note: "Project_Id" maps to the "project_id" column via the
     *        @JoinColumn(name = "project_id") on the project field.
     *
     * Example usage:
     *   stageRepository.findByProjectId(1L)
     *   → Returns all stages for Project with id = 1
     */
    List<DeploymentStage> findByProjectId(Long projectId);

    /**
     * Find all DeploymentStages with a specific status.
     *
     * Generated SQL:
     *   SELECT * FROM deployment_stages WHERE status = ?
     *
     * Example usage:
     *   stageRepository.findByStatus(StageStatus.PENDING)
     *   → Returns all stages that are currently PENDING
     */
    List<DeploymentStage> findByStatus(StageStatus status);

    /**
     * Find all DeploymentStages for a specific project AND with a specific status.
     *
     * Generated SQL:
     *   SELECT * FROM deployment_stages WHERE project_id = ? AND status = ?
     *
     * Example usage:
     *   stageRepository.findByProjectIdAndStatus(1L, StageStatus.FAILED)
     *   → Returns all FAILED stages for Project with id = 1
     */
    List<DeploymentStage> findByProjectIdAndStatus(Long projectId, StageStatus status);

    /**
     * Find all DeploymentStages that have been approved or not approved.
     *
     * Generated SQL:
     *   SELECT * FROM deployment_stages WHERE approved = ?
     *
     * Example usage:
     *   stageRepository.findByApproved(true)  → All approved stages
     *   stageRepository.findByApproved(false) → All pending approval stages
     */
    List<DeploymentStage> findByApproved(Boolean approved);
}
