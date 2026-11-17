package com.elijah.expenseclaims.util;

import com.elijah.expenseclaims.data.models.Employee;
import com.elijah.expenseclaims.dto.request.EmployeeRequest;

public class Mapper {
    public static Employee mapToEmployee(EmployeeRequest request) {
        Employee newEmployee = new Employee();
        newEmployee.setName(request.name());
        newEmployee.setEmail(request.email());
        newEmployee.setRole(request.role());
        return newEmployee;
    }
    public static Employee mapToEmployee(EmployeeRequest request,Employee employee){
        employee.setName(request.name());
        employee.setEmail(request.email());
        employee.setRole(request.role());
        return employee;
    }
}
