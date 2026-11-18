package com.elijah.expenseclaims.service;

import com.elijah.expenseclaims.data.models.Employee;
import com.elijah.expenseclaims.data.models.Role;
import com.elijah.expenseclaims.data.repositories.EmployeeRepository;
import com.elijah.expenseclaims.exception.ForbiddenException;
import com.elijah.expenseclaims.exception.UnauthorizedException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class AuthServiceImpl implements AuthService {

    private static final String INVALID = "Invalid employee id or access key";

    private final EmployeeRepository employeeRepository;

    public AuthServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public Employee authenticate(Long employeeId, String accessKey) {
        if (employeeId == null || accessKey == null) {
            throw new UnauthorizedException(INVALID);
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new UnauthorizedException(INVALID));

        boolean keyMatches = MessageDigest.isEqual(
                employee.getAccessKey().getBytes(StandardCharsets.UTF_8),
                accessKey.getBytes(StandardCharsets.UTF_8));

        if (!keyMatches) {
            throw new UnauthorizedException(INVALID);
        }
        return employee;
    }

    @Override
    public Employee requireManager(Long employeeId, String accessKey) {
        Employee employee = authenticate(employeeId, accessKey);
        if (employee.getRole() != Role.MANAGER) {
            throw new ForbiddenException("Only managers can perform this action");
        }
        return employee;
    }
}