package com.elijah.expenseclaims.dto.response;

import com.elijah.expenseclaims.data.models.ClaimStatus;
import com.elijah.expenseclaims.data.models.ExpenseClaim;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ClaimResponse(
        Long id,
        Long employeeId,
        String employeeName,
        BigDecimal amount,
        String category,
        String description,
        LocalDate expenseDate,
        ClaimStatus status,
        String decisionReason,
        Long decidedById,
        Instant decidedAt,
        Instant createdAt
) {
    public static ClaimResponse from(ExpenseClaim c) {
        return new ClaimResponse(
                c.getId(),
                c.getEmployee().getId(),
                c.getEmployee().getName(),
                c.getAmount(),
                c.getCategory(),
                c.getDescription(),
                c.getExpenseDate(),
                c.getStatus(),
                c.getDecisionReason(),
                c.getDecidedBy() == null ? null : c.getDecidedBy().getId(),
                c.getDecidedAt(),
                c.getCreatedAt()
        );
    }
}
