package com.elijah.expenseclaims.controller;

import com.elijah.expenseclaims.data.models.ClaimStatus;
import com.elijah.expenseclaims.dto.request.ApproveRequest;
import com.elijah.expenseclaims.dto.request.ClaimRequest;
import com.elijah.expenseclaims.dto.request.RejectRequest;
import com.elijah.expenseclaims.service.ClaimService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClaimController.class)
class ClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClaimService claimService;

    static Stream<String> validClaims() {
        return Stream.of(
                """
                {"amount": 20000, "category": "TRANSPORT", "description": "Taxi", "expenseDate": "2026-11-17"}
                """,
                """
                {"amount": 500000, "category": "EQUIPMENT", "expenseDate": "2026-11-16"}
                """
        );
    }

    static Stream<String> invalidClaims() {
        return Stream.of(
                """
                {"amount": 0, "category": "TRANSPORT", "expenseDate": "2026-11-17"}
                """,
                """
                {"amount": -50, "category": "TRANSPORT", "expenseDate": "2026-11-17"}
                """,
                """
                {"amount": 20000, "category": "", "expenseDate": "2026-11-17"}
                """,
                """
                {"amount": 20000, "category": "TRANSPORT"}
                """
        );
    }

    @ParameterizedTest
    @MethodSource("validClaims")
    void shouldSubmitClaim(String requestBody) throws Exception {

        mockMvc.perform(post("/api/claims")
                        .header("X-Employee-Id", 1)
                        .header("X-Access-Key", "key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        verify(claimService).submit(eq(1L), eq("key"), any(ClaimRequest.class));
    }

    @ParameterizedTest
    @MethodSource("invalidClaims")
    void shouldRejectInvalidClaim(String requestBody) throws Exception {

        mockMvc.perform(post("/api/claims")
                        .header("X-Employee-Id", 1)
                        .header("X-Access-Key", "key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(claimService, never()).submit(any(), any(), any());
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {

        mockMvc.perform(post("/api/claims")
                        .header("X-Employee-Id", 1)
                        .header("X-Access-Key", "key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "amount": 20000,
                            "category":
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldApproveClaim() throws Exception {

        mockMvc.perform(post("/api/claims/5/approve")
                        .header("X-Employee-Id", 1)
                        .header("X-Access-Key", "key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"Approved by finance\"}"))
                .andExpect(status().isOk());

        verify(claimService).approve(eq(1L), eq("key"), eq(5L), any(ApproveRequest.class));
    }

    @Test
    void shouldRejectClaimWithReason() throws Exception {

        mockMvc.perform(post("/api/claims/5/reject")
                        .header("X-Employee-Id", 1)
                        .header("X-Access-Key", "key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"No receipt\"}"))
                .andExpect(status().isOk());

        verify(claimService).reject(eq(1L), eq("key"), eq(5L), any(RejectRequest.class));
    }

    @Test
    void shouldRefuseRejectionWithoutReason() throws Exception {

        mockMvc.perform(post("/api/claims/5/reject")
                        .header("X-Employee-Id", 1)
                        .header("X-Access-Key", "key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"\"}"))
                .andExpect(status().isBadRequest());

        verify(claimService, never()).reject(any(), any(), any(), any());
    }

    @Test
    void shouldListPendingClaims() throws Exception {

        mockMvc.perform(get("/api/claims")
                        .param("status", "SUBMITTED")
                        .header("X-Employee-Id", 1)
                        .header("X-Access-Key", "key"))
                .andExpect(status().isOk());

        verify(claimService).list(eq(1L), eq("key"), eq(ClaimStatus.SUBMITTED), isNull());
    }
}