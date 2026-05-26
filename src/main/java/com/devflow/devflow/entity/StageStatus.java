package com.devflow.devflow.entity;

/**
 * StageStatus Enum
 *
 * Defines all the valid status values a DeploymentStage can have.
 * Using an Enum prevents invalid values like typos ("sucess", "Pending", etc.)
 *
 * Lifecycle of a stage:
 *   PENDING --> IN_PROGRESS --> SUCCESS
 *                          --> FAILED
 *                          --> APPROVED
 */
public enum StageStatus {

    /**
     * The stage has been created but work has not started yet.
     * This is the default initial status.
     */
    PENDING,

    /**
     * Work is currently underway on this deployment stage.
     */
    IN_PROGRESS,

    /**
     * The deployment stage completed successfully.
     */
    SUCCESS,

    /**
     * The deployment stage encountered an error and failed.
     */
    FAILED,

    /**
     * The deployment stage has been reviewed and approved by a team lead.
     */
    APPROVED
}
