package com.elijah.expenseclaims.dto.response;

import com.elijah.expenseclaims.data.models.Employee;
import com.elijah.expenseclaims.data.models.Role;

public record EmployeeResponse(Long id, String name, String email, Role role) {

    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(e.getId(), e.getName(), e.getEmail(), e.getRole());
    }
}
