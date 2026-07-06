package org.example.repository;

import org.example.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * SPRING DATA JPA REPOSITORY — HOW IT WORKS
 * -------------------------------------------
 * By extending JpaRepository<Department, Long>:
 *   • Department = the entity type this repo manages
 *   • Long       = the type of the primary key (@Id field)
 *
 * Spring Data JPA automatically provides these methods at runtime
 * WITHOUT you writing a single SQL query:
 *
 *   save(entity)               → INSERT or UPDATE
 *   findById(id)               → SELECT WHERE id = ?
 *   findAll()                  → SELECT * FROM department
 *   deleteById(id)             → DELETE WHERE id = ?
 *   existsById(id)             → SELECT COUNT(*) WHERE id = ?
 *   count()                    → SELECT COUNT(*)
 *
 * You can also add custom query methods just by naming them correctly:
 *   findByName(String name)    → SELECT * FROM department WHERE name = ?
 *   findByLocation(String loc) → SELECT * FROM department WHERE location = ?
 *
 * Spring parses the method name and generates the SQL automatically!
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    // Custom finder — Spring generates: SELECT * FROM department WHERE name = ?
    Department findByName(String name);
}
