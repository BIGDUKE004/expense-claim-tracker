package com.elijah.expenseclaims.controller;

import com.elijah.expenseclaims.dto.request.EmployeeRequest;
import com.elijah.expenseclaims.dto.response.EmployeePublicResponse;
import com.elijah.expenseclaims.dto.response.EmployeeResponse;
import com.elijah.expenseclaims.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(
            @RequestHeader("X-Employee-Id") Long actingEmployeeId,
            @RequestBody EmployeeRequest request) {
        return employeeService.create(actingEmployeeId, request);
    }

    @GetMapping
    public List<EmployeeResponse> list(
            @RequestHeader("X-Employee-Id") Long actingEmployeeId) {
        return employeeService.list(actingEmployeeId);
    }

    @GetMapping("/{id}")
    public EmployeeResponse getById(
            @RequestHeader("X-Employee-Id") Long actingEmployeeId,
            @PathVariable Long id) {
        return employeeService.getById(actingEmployeeId, id);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(
            @RequestHeader("X-Employee-Id") Long actingEmployeeId,
            @PathVariable Long id,
            @RequestBody EmployeeRequest request) {
        return employeeService.update(actingEmployeeId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @RequestHeader("X-Employee-Id") Long actingEmployeeId,
            @PathVariable Long id) {
        employeeService.delete(actingEmployeeId, id);
    }

    @GetMapping("/public")
    public List<EmployeePublicResponse> listPublic() {
        return employeeService.listPublic();
    }
}