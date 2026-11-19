package com.elijah.expenseclaims.service;

import com.elijah.expenseclaims.dto.request.EmployeeRequest;
import com.elijah.expenseclaims.dto.response.EmployeePublicResponse;
import com.elijah.expenseclaims.dto.response.EmployeeResponse;

import java.util.List;

public interface EmployeeService {
    void verifyManager(Long actingEmployeeId);

    EmployeeResponse create(Long actingEmployeeId, EmployeeRequest request);

    List<EmployeeResponse> list(Long actingEmployeeId);

    EmployeeResponse getById(Long actingEmployeeId, Long id);

    List<EmployeePublicResponse> listPublic();

    EmployeeResponse update(Long actingEmployeeId, Long id, EmployeeRequest request);

    void delete(Long actingEmployeeId, Long id);
}
