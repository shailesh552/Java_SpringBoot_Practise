package org.example.controller;

import org.example.entity.Employee;
import org.example.entity.Department;
import org.example.repository.DepartmentRepository;
import org.example.repository.EmployeeRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * EMPLOYEE CRUD REST CONTROLLER
 * --------------------------------
 * Base URL: /api/employees
 *
 * Endpoint summary:
 *   POST   /api/employees                        → Create employee (requires departmentId)
 *   GET    /api/employees                        → Get all employees
 *   GET    /api/employees/{id}                   → Get one by ID
 *   PUT    /api/employees/{id}                   → Update name/salary
 *   DELETE /api/employees/{id}                   → Delete by ID
 *   GET    /api/employees/department/{deptId}    → Get employees by department
 *   GET    /api/employees/salary?min=50000       → Get employees with salary >= min
 */
@RestController
@RequestMapping("/api/employees")
@ConditionalOnProperty(name = "app.db.enabled", havingValue = "true", matchIfMissing = true)
public class EmployeeController {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeController(EmployeeRepository employeeRepository,
                               DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    // -------------------------------------------------------------------------
    // CREATE — POST /api/employees?departmentId=1
    // Body: { "name": "Alice", "salary": 75000 }
    //
    // We pass departmentId as a query param so we can look up the Department entity
    // and link it via the foreign key.
    // -------------------------------------------------------------------------
    @PostMapping
    public ResponseEntity<?> createEmployee(@RequestBody Employee employee,
                                             @RequestParam Long departmentId) {
        // Find the Department that this employee belongs to
        Department dept = departmentRepository.findById(departmentId).orElse(null);
        if (dept == null) {
            return ResponseEntity.badRequest().body("Department not found with id: " + departmentId);
        }
        employee.setDepartment(dept);
        // Hibernate runs: INSERT INTO employee (name, salary, department_id) VALUES (?, ?, ?)
        Employee saved = employeeRepository.save(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // -------------------------------------------------------------------------
    // READ ALL — GET /api/employees
    // -------------------------------------------------------------------------
    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // -------------------------------------------------------------------------
    // READ ONE — GET /api/employees/{id}
    // -------------------------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Long id) {
        return employeeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // -------------------------------------------------------------------------
    // UPDATE — PUT /api/employees/{id}
    // Body: { "name": "Alice Smith", "salary": 85000 }
    // (To change department, also pass ?departmentId=2)
    // -------------------------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable Long id,
                                             @RequestBody Employee updatedData,
                                             @RequestParam(required = false) Long departmentId) {
        return employeeRepository.findById(id)
                .map(existing -> {
                    existing.setName(updatedData.getName());
                    existing.setSalary(updatedData.getSalary());

                    // Optionally reassign to a different department
                    if (departmentId != null) {
                        Department dept = departmentRepository.findById(departmentId).orElse(null);
                        if (dept == null) {
                            // Can't use ResponseEntity inside map easily, so throw a runtime signal
                            throw new IllegalArgumentException("Department not found: " + departmentId);
                        }
                        existing.setDepartment(dept);
                    }
                    // Hibernate runs: UPDATE employee SET name=?, salary=?, department_id=? WHERE id=?
                    return ResponseEntity.ok(employeeRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // -------------------------------------------------------------------------
    // DELETE — DELETE /api/employees/{id}
    // -------------------------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        if (!employeeRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        employeeRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // BONUS: GET BY DEPARTMENT — GET /api/employees/department/{deptId}
    // Uses the derived query: findByDepartmentId()
    // -------------------------------------------------------------------------
    @GetMapping("/department/{deptId}")
    public List<Employee> getByDepartment(@PathVariable Long deptId) {
        return employeeRepository.findByDepartmentId(deptId);
    }

    // -------------------------------------------------------------------------
    // BONUS: GET BY MIN SALARY — GET /api/employees/salary?min=50000
    // Uses the @Query JPQL method
    // -------------------------------------------------------------------------
    @GetMapping("/salary")
    public List<Employee> getBySalary(@RequestParam double min) {
        return employeeRepository.findBySalaryGreaterThanEqual(min);
    }
}
