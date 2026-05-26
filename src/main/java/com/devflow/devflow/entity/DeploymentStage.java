package com.devflow.devflow.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * DeploymentStage Entity
 *
 * Represents a single stage in a project's deployment pipeline.
 * Examples: "Build", "Unit Tests", "Integration Tests", "Deploy to Staging", "Deploy to Production"
 *
 * Maps to the "deployment_stages" table in the H2 database.
 * Many DeploymentStages belong to ONE Project (Many-to-One relationship).
 */
@Entity                                  // Marks this class as a JPA Entity (= a database table)
@Table(name = "deployment_stages")       // The actual table name in the database
@Getter                                  // Lombok: auto-generates all getters
@Setter                                  // Lombok: auto-generates all setters
@NoArgsConstructor                       // Lombok: no-argument constructor (required by JPA)
@AllArgsConstructor                      // Lombok: constructor with all fields
@Builder                                 // Lombok: enables Builder pattern
@ToString                                // Lombok: auto-generates toString() for logging
public class DeploymentStage {

    /**
     * Primary Key - Unique identifier for each deployment stage.
     * Auto-incremented by the database (1, 2, 3...).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of this deployment stage.
     * Examples: "Build", "Unit Test", "Deploy to Staging"
     *
     * nullable = false → Cannot be blank
     */
    @Column(name = "stage_name", nullable = false)
    private String stageName;

    /**
     * The current status of this stage.
     *
     * @Enumerated(EnumType.STRING) → Stores the enum value as a STRING in the database
     *   e.g., stores "PENDING" instead of 0, "SUCCESS" instead of 2
     *   This makes the database readable by humans and safe if enum order changes.
     *
     * @Builder.Default → Sets the default value when using the Builder pattern
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StageStatus status = StageStatus.PENDING;   // New stages always start as PENDING

    /**
     * Whether this stage has been approved by a reviewer.
     * false = not yet approved, true = approved
     *
     * @Builder.Default → Default value is false (not approved yet)
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean approved = false;

    /**
     * The timestamp when this stage was created or last updated.
     * We set this automatically in the service layer.
     */
    @Column(name = "timestamp")
    private LocalDateTime timestamp;

    /**
     * The Project this stage belongs to.
     *
     * @ManyToOne → Many stages can belong to ONE project
     *
     * fetch = FetchType.LAZY → The associated Project is only loaded from DB
     *                          when actually accessed (better performance)
     *
     * @JoinColumn(name = "project_id") → Creates a "project_id" foreign key column
     *                                    in the deployment_stages table
     *                                    nullable = false → Every stage MUST belong to a project
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    @ToString.Exclude       // Prevents infinite loop in toString()
    @JsonIgnore             // Prevents infinite loop in JSON: Stage → Project → Stage → ...
    private Project project;
}
