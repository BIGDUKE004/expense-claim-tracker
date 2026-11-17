package com.elijah.expenseclaims.data.repositories;
import com.elijah.expenseclaims.data.models.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmail(String email);
}