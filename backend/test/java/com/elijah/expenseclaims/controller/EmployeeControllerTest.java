
package com.elijah.expenseclaims.controller;

import com.elijah.expenseclaims.dto.request.EmployeeRequest;
import com.elijah.expenseclaims.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    static Stream<Arguments> employeeCreationCases() {
        return Stream.of(
                Arguments.of(
                        """
                        {
                            "name": "David",
                            "email": "david@example.com",
                            "role": "MANAGER"
                        }
                        """,
                        201
                ),
                Arguments.of(
                        """
                        {
                            "name": "John",
                            "email": "john@example.com",
                            "role": "STAFF"
                        }
                        """,
                        201
                ),
                Arguments.of(
                        """
                        {
                            "name": "Miracle",
                            "email": "miracle@example.com",
                            "role": "STAFF"
                        }
                        """,
                        201
                )
        );
    }

    @ParameterizedTest
    @MethodSource("employeeCreationCases")
    void shouldCreateEmployee(String requestBody, int expectedStatus)
            throws Exception {

        when(employeeService.create(
                eq(1L),
                any(EmployeeRequest.class)
        )).thenReturn(null);

        mockMvc.perform(post("/api/employees")
                        .header("X-Employee-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().is(expectedStatus));

        verify(employeeService).create(
                eq(1L),
                any(EmployeeRequest.class)
        );
    }

    @Test
    void shouldRejectRequestWhenEmployeeIdHeaderIsMissing()
            throws Exception {

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "name": "David",
                            "email": "david@example.com",
                            "role": "MANAGER"
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {

        mockMvc.perform(post("/api/employees")
                        .header("X-Employee-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "name": "David",
                            "email":
                        }
                        """))
                .andExpect(status().isBadRequest());
    }
}
