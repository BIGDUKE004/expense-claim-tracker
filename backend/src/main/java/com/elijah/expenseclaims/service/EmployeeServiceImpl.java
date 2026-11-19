package com.elijah.expenseclaims.service;
import com.elijah.expenseclaims.data.models.Employee;
import com.elijah.expenseclaims.data.models.Role;
import com.elijah.expenseclaims.data.repositories.EmployeeRepository;
import com.elijah.expenseclaims.dto.request.EmployeeRequest;
import com.elijah.expenseclaims.dto.response.EmployeePublicResponse;
import com.elijah.expenseclaims.dto.response.EmployeeResponse;
import com.elijah.expenseclaims.exception.EmployeeNotFoundException;
import com.elijah.expenseclaims.exception.UnauthorizedException;
import com.elijah.expenseclaims.util.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public void verifyManager(Long actingEmployeeId) {
        Employee employee = employeeRepository.findById(actingEmployeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Acting employee not found"));

        if (employee.getRole() != Role.MANAGER) {
            throw new UnauthorizedException("Only managers can manage employees");
        }
    }

    @Override
    public EmployeeResponse create(Long actingEmployeeId, EmployeeRequest request) {

        verifyManager(actingEmployeeId);

        Employee employee = Mapper.mapToEmployee(request);

        employee.setAccessKey(UUID.randomUUID().toString());

        Employee saved = employeeRepository.save(employee);

        return EmployeeResponse.from(saved);
    }

    @Override
    public List<EmployeeResponse> list(Long actingEmployeeId) {

        verifyManager(actingEmployeeId);

        return employeeRepository.findAll().stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    @Override
    public EmployeeResponse getById(Long actingEmployeeId, Long id) {

        verifyManager(actingEmployeeId);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee not found"));

        return EmployeeResponse.from(employee);
    }

    @Override
    public List<EmployeePublicResponse> listPublic() {
        return employeeRepository.findAll().stream()
                .map(EmployeePublicResponse::from)
                .toList();
    }

    @Override
    public EmployeeResponse update(
            Long actingEmployeeId,
            Long id,
            EmployeeRequest request) {

        verifyManager(actingEmployeeId);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee not found"));
        Employee updateEmployee = Mapper.mapToEmployee(request, employee);

        Employee updated = employeeRepository.save(updateEmployee);

        return EmployeeResponse.from(updated);
    }

    @Override
    public void delete(Long actingEmployeeId, Long id) {

        verifyManager(actingEmployeeId);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee not found"));

        employeeRepository.delete(employee);
    }
}