package com.elijah.expenseclaims.event;

import java.math.BigDecimal;
import java.time.Instant;

public record ClaimEvent(
        Long claimId,
        Long employeeId,
        BigDecimal amount,
        String status,
        Long actedBy,
        String reason,
        Instant occurredAt
) {}