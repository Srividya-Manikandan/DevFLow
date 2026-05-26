package com.devflow.devflow.entity;

/**
 * UserRole Enum
 *
 * Defines the valid roles for users in the DevFlow pipeline automation system.
 * These roles map directly to the RBAC authorization gates in the frontend and backend.
 */
public enum UserRole {
    /**
     * Admin: Full root access to create/delete projects, manage stages, and approve deployments.
     */
    ADMIN,

    /**
     * Builder: Technical engineer responsible for configuring stages and initiating builds.
     */
    BUILDER,

    /**
     * Tester: Quality engineers responsible for running/verifying automated or manual test stages.
     */
    TESTER,

    /**
     * QA (Quality Assurance): Senior auditors responsible for reviewing test results and signing off on approvals.
     */
    QA,

    /**
     * Viewer: Read-only stakeholders who observe pipeline progression without editing rights.
     */
    VIEWER
}
