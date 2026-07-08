package org.example.repository;

import org.example.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Employee repository — extends JpaRepository for full CRUD out of the box.
 *
 * Also demonstrates two styles of custom queries:
 *   1. Derived query methods (Spring parses the method name)
 *   2. JPQL @Query  (you write the query, but use entity/field names not table/column names)
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // 1. JPQL QUERY: Query by department.id (the foreign key)
    //    The Employee entity has a "department" field (not "departmentId")
    @Query("SELECT e FROM Employee e WHERE e.department.id = :departmentId")
    List<Employee> findByDepartmentId(@Param("departmentId") Long departmentId);

    // 2. JPQL QUERY: Uses entity class name (Employee) and field name (salary), NOT SQL table/column names.
    //    Hibernate translates this to: SELECT * FROM employee WHERE salary >= ?
    @Query("SELECT e FROM Employee e WHERE e.salary >= :minSalary")
    List<Employee> findBySalaryGreaterThanEqual(@Param("minSalary") double minSalary);
}
