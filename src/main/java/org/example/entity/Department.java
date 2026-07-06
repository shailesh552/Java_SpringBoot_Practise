package org.example.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA ENTITY — HOW CLASS FIELDS MAP TO DATABASE COLUMNS
 * -------------------------------------------------------
 * When Spring Boot starts, Hibernate reads this class and:
 *   1. Creates (or validates) a table called "department" in PostgreSQL
 *   2. Maps each annotated field to a column in that table
 *
 * Without JPA you would write SQL manually:
 *   CREATE TABLE department (id BIGSERIAL PRIMARY KEY, name VARCHAR(100) NOT NULL, location VARCHAR(100));
 * With JPA, Hibernate generates that DDL for you from the annotations below.
 */

@Entity                          // Marks this class as a JPA entity (mapped to a DB table)
@Table(name = "department")      // Optional: explicitly names the table. Default = class name lowercase.
public class Department {

    /**
     * @Id       — this field is the PRIMARY KEY of the table
     * @GeneratedValue — Hibernate auto-generates the value
     *   strategy = IDENTITY → uses Postgres SERIAL / auto-increment column (most common for Postgres)
     *
     * DB column: id BIGSERIAL PRIMARY KEY
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * @Column — maps this field to a column named "name", NOT NULL, max 100 chars
     * If you omit @Column, Hibernate uses the field name as the column name.
     *
     * DB column: name VARCHAR(100) NOT NULL
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * No @Column here — Hibernate defaults:
     *   column name = "location", nullable = true, length = 255
     *
     * DB column: location VARCHAR(255)
     */
    private String location;

    /**
     * ONE Department has MANY Employees.
     * mappedBy = "department" means: "the 'department' field inside Employee owns this relationship"
     *            (i.e., the foreign key column lives in the employee table, NOT here)
     * cascade = ALL   → saving/deleting a Department cascades to its Employees
     * fetch = LAZY    → employees are NOT loaded from DB until you explicitly access this list
     *                   (avoids loading thousands of employees just because you fetched a department)
     *
     * This field does NOT create any column in the department table. It only lets us
     * navigate from Department → List<Employee> in Java code.
     */
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Employee> employees = new ArrayList<>();

    // --- Constructors ---

    public Department() {} // JPA requires a no-arg constructor

    public Department(String name, String location) {
        this.name = name;
        this.location = location;
    }

    // --- Getters & Setters ---

    public Long getId()               { return id; }
    public void setId(Long id)        { this.id = id; }

    public String getName()           { return name; }
    public void setName(String name)  { this.name = name; }

    public String getLocation()             { return location; }
    public void setLocation(String location){ this.location = location; }

    public List<Employee> getEmployees()             { return employees; }
    public void setEmployees(List<Employee> employees){ this.employees = employees; }
}
