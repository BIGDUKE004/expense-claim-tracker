package com.elijah.expenseclaims.service;

import com.elijah.expenseclaims.data.models.ClaimStatus;
import com.elijah.expenseclaims.exception.BadRequestException;
import com.elijah.expenseclaims.exception.ConflictException;
import com.elijah.expenseclaims.exception.ForbiddenException;

import java.math.BigDecimal;

public class ClaimRules {

    public static final BigDecimal REASON_LIMIT = new BigDecimal("500000");

    public static void checkCanDecide(Long claimOwnerId, Long managerId, ClaimStatus status) {
        if (claimOwnerId.equals(managerId)) {
            throw new ForbiddenException("Managers cannot decide their own claims");
        }
        if (status != ClaimStatus.SUBMITTED) {
            throw new ConflictException("Claim has already been " + status.name().toLowerCase());
        }
    }

    public static void checkApprovalReason(BigDecimal amount, String reason) {
        boolean needsReason = amount.compareTo(REASON_LIMIT) > 0;
        boolean hasNoReason = reason == null || reason.isBlank();
        if (needsReason && hasNoReason) {
            throw new BadRequestException("A reason is required to approve claims above NGN 500,000");
        }
    }
}