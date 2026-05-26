package com.devflow.devflow.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Project Entity
 *
 * Represents a software project in the DevFlow system.
 * Maps to the "projects" table in the H2 database.
 *
 * One Project can have many DeploymentStages (One-to-Many relationship).
 */
@Entity                          // Marks this class as a JPA Entity (= a database table)
@Table(name = "projects")        // The actual table name in the database will be "projects"
@Getter                          // Lombok: auto-generates all getters (getId(), getName(), etc.)
@Setter                          // Lombok: auto-generates all setters (setId(), setName(), etc.)
@NoArgsConstructor               // Lombok: auto-generates a no-argument constructor (required by JPA)
@AllArgsConstructor              // Lombok: auto-generates a constructor with ALL fields as parameters
@Builder                         // Lombok: enables the Builder pattern (Project.builder().name("X").build())
@ToString                        // Lombok: auto-generates a readable toString() for logging
public class Project {

    /**
     * Primary Key - Unique identifier for each project.
     *
     * @Id          → Marks this field as the primary key column
     * @GeneratedValue → Auto-increments the ID (1, 2, 3...) — you never set this manually
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the software project.
     *
     * @Column(nullable = false) → This field CANNOT be empty/null in the database
     */
    @Column(name = "project_name", nullable = false)
    private String projectName;

    /**
     * The owner/team responsible for this project.
     *
     * @Column(nullable = false) → This field CANNOT be empty/null in the database
     */
    @Column(nullable = false)
    private String owner;

    /**
     * The timestamp when this project was created.
     * We set this automatically in the service layer — the user doesn't provide it.
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * List of all DeploymentStages that belong to this project.
     *
     * @OneToMany → One Project can have MANY DeploymentStages
     *
     * mappedBy = "project" → Tells JPA that the "project" field in
     *                         DeploymentStage owns this relationship
     *
     * cascade = CascadeType.ALL → If we delete a Project, all its
     *                              DeploymentStages are also deleted automatically
     *
     * fetch = FetchType.LAZY → Stages are only loaded from DB when actually accessed
     *                          (better performance — don't load what you don't need)
     *
     * orphanRemoval = true → If a stage is removed from this list, delete it from DB too
     */
    @OneToMany(
        mappedBy = "project",
        cascade = CascadeType.ALL,
        fetch = FetchType.LAZY,
        orphanRemoval = true
    )
    @ToString.Exclude           // Prevents infinite loop in toString()
    @JsonIgnore                 // Prevents LazyInitializationException: fetch stages via /api/stages/project/{id}
    @Builder.Default            // Required by Lombok @Builder to use the default value below
    private List<DeploymentStage> deploymentStages = new ArrayList<>();
}
