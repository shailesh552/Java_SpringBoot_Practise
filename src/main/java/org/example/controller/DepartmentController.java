package org.example.controller;

import org.example.entity.Department;
import org.example.repository.DepartmentRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * DEPARTMENT CRUD REST CONTROLLER
 * --------------------------------
 * Base URL: /api/departments
 *
 * Endpoint summary:
 *   POST   /api/departments           → Create department
 *   GET    /api/departments           → Get all departments
 *   GET    /api/departments/{id}      → Get one by ID
 *   PUT    /api/departments/{id}      → Update by ID
 *   DELETE /api/departments/{id}      → Delete by ID
 */
@RestController
@RequestMapping("/api/departments")
@ConditionalOnProperty(name = "app.db.enabled", havingValue = "true", matchIfMissing = true)
public class DepartmentController {

    // Spring injects the repository — no need to write repository implementation manually.
    private final DepartmentRepository departmentRepository;

    public DepartmentController(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    // -------------------------------------------------------------------------
    // CREATE — POST /api/departments
    // Body: { "name": "Engineering", "location": "New York" }
    // -------------------------------------------------------------------------
    @PostMapping
    public ResponseEntity<Department> createDepartment(@RequestBody Department department) {
        // save() → Hibernate runs: INSERT INTO department (name, location) VALUES (?, ?)
        Department saved = departmentRepository.save(department);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // -------------------------------------------------------------------------
    // READ ALL — GET /api/departments
    // -------------------------------------------------------------------------
    @GetMapping
    public List<Department> getAllDepartments() {
        // findAll() → Hibernate runs: SELECT * FROM department
        return departmentRepository.findAll();
    }

    // -------------------------------------------------------------------------
    // READ ONE — GET /api/departments/{id}
    // -------------------------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<Department> getDepartmentById(@PathVariable Long id) {
        // findById() returns Optional<Department>
        return departmentRepository.findById(id)
                .map(ResponseEntity::ok)                              // found → 200 OK
                .orElse(ResponseEntity.notFound().build());           // not found → 404
    }

    // -------------------------------------------------------------------------
    // UPDATE — PUT /api/departments/{id}
    // Body: { "name": "Engineering Updated", "location": "Boston" }
    // -------------------------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<Department> updateDepartment(@PathVariable Long id,
                                                       @RequestBody Department updatedData) {
        return departmentRepository.findById(id)
                .map(existing -> {
                    existing.setName(updatedData.getName());
                    existing.setLocation(updatedData.getLocation());
                    // save() on an existing entity → Hibernate runs: UPDATE department SET ... WHERE id = ?
                    Department saved = departmentRepository.save(existing);
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // -------------------------------------------------------------------------
    // DELETE — DELETE /api/departments/{id}
    // -------------------------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        if (!departmentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        // deleteById() → Hibernate runs: DELETE FROM department WHERE id = ?
        departmentRepository.deleteById(id);
        return ResponseEntity.noContent().build();  // 204 No Content
    }
}
