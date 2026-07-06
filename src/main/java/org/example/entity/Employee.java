package org.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

/**
 * JPA ENTITY — EMPLOYEE
 * -------------------------------------------------------
 * Hibernate will create/alter this table in PostgreSQL:
 *
 *   CREATE TABLE employee (
 *       id          BIGSERIAL PRIMARY KEY,
 *       name        VARCHAR(100) NOT NULL,
 *       salary      DOUBLE PRECISION NOT NULL,
 *       department_id BIGINT REFERENCES department(id)   ← FOREIGN KEY
 *   );
 *
 * KEY CONCEPT: The @ManyToOne relationship is what creates the foreign key column
 * "department_id" in the employee table. Employee is the "owning side" of the
 * relationship.
 */

@Entity
@Table(name = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * @Column with columnDefinition = "float8":
     * You can even write raw SQL column type if needed.
     * Here we just use the default mapping: Java double → SQL DOUBLE PRECISION
     */
    @Column(nullable = false)
    private double salary;

    /**
     * MANY Employees belong to ONE Department.
     *
     * @ManyToOne — tells Hibernate: multiple employee rows can point to the same department row.
     * @JoinColumn — specifies the FOREIGN KEY column name in the employee table.
     *   name = "department_id" → creates column: department_id BIGINT REFERENCES department(id)
     *
     * This is the "owning side" — the foreign key lives HERE in the employee table.
     *
     * @JsonIgnore — prevents infinite recursion when serializing to JSON
     *   (Employee → Department → List<Employee> → Employee → ... would loop forever)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")   // FK column in "employee" table
    @JsonIgnore                            // break the circular JSON reference
    private Department department;

    // --- Constructors ---

    public Employee() {} // JPA requires a no-arg constructor

    public Employee(String name, double salary, Department department) {
        this.name = name;
        this.salary = salary;
        this.department = department;
    }

    // --- Getters & Setters ---

    public Long getId()             { return id; }
    public void setId(Long id)      { this.id = id; }

    public String getName()             { return name; }
    public void setName(String name)    { this.name = name; }

    public double getSalary()           { return salary; }
    public void setSalary(double salary){ this.salary = salary; }

    public Department getDepartment()               { return department; }
    public void setDepartment(Department department){ this.department = department; }

    /**
     * Convenience getter so the REST response includes the department name
     * without needing to load the full Department object in JSON.
     * This is a transient (non-mapped) method — no DB column is created.
     */
    @Transient
    public Long getDepartmentId() {
        return department != null ? department.getId() : null;
    }
}
