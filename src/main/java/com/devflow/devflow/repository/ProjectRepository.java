package com.devflow.devflow.repository;

import com.devflow.devflow.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ProjectRepository - Data Access Layer for Project entity
 *
 * By extending JpaRepository, Spring Data JPA automatically provides
 * the following ready-to-use methods — NO implementation needed:
 *
 *   save(project)            → INSERT or UPDATE a project in the database
 *   findById(id)             → SELECT a project by its ID (returns Optional<Project>)
 *   findAll()                → SELECT all projects from the database
 *   deleteById(id)           → DELETE a project by its ID
 *   existsById(id)           → Check if a project with this ID exists (returns boolean)
 *   count()                  → Returns the total number of projects in the database
 *
 * JpaRepository<Project, Long>
 *   ↑ Entity type            ↑ Type of the Primary Key (our id field is Long)
 *
 * @Repository → Marks this as a Spring-managed Repository bean.
 *               Also enables Spring to translate database exceptions into
 *               Spring's unified exception hierarchy.
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Custom Query Method: Find all projects owned by a specific owner.
     *
     * Spring Data JPA reads the method name and automatically generates
     * the correct SQL query:
     *   SELECT * FROM projects WHERE owner = ?
     *
     * No @Query annotation needed — the method name IS the query!
     * Convention: findBy + FieldName
     *
     * Example usage:
     *   projectRepository.findByOwner("Team Alpha")
     *   → Returns all projects where owner = "Team Alpha"
     */
    List<Project> findByOwner(String owner);

    /**
     * Custom Query Method: Find all projects whose name contains a keyword.
     *
     * Generated SQL:
     *   SELECT * FROM projects WHERE project_name LIKE '%keyword%'
     *
     * Example usage:
     *   projectRepository.findByProjectNameContainingIgnoreCase("flow")
     *   → Returns "DevFlow", "Workflow", "AirFlow", etc.
     */
    List<Project> findByProjectNameContainingIgnoreCase(String keyword);
}
