package com.elijah.expenseclaims.service;

import com.elijah.expenseclaims.data.models.Employee;

public interface AuthService {

    Employee authenticate(Long employeeId, String accessKey);

    Employee requireManager(Long employeeId, String accessKey);
}