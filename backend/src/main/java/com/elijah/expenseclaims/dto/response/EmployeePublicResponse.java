package com.elijah.expenseclaims.dto.response;

import com.elijah.expenseclaims.data.models.Employee;

public record EmployeePublicResponse(Long id, String name) {

    public static EmployeePublicResponse from(Employee employee) {
        return new EmployeePublicResponse(
                employee.getId(),
                employee.getName()
        );
    }
}
