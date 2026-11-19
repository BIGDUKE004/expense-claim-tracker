package com.elijah.expenseclaims.service;

import com.elijah.expenseclaims.data.models.ClaimStatus;
import com.elijah.expenseclaims.exception.BadRequestException;
import com.elijah.expenseclaims.exception.ConflictException;
import com.elijah.expenseclaims.exception.ForbiddenException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClaimRulesTest {

    @Test
    void managerCannotDecideTheirOwnClaim() {
        assertThrows(ForbiddenException.class,
                () -> ClaimRules.checkCanDecide(1L, 1L, ClaimStatus.SUBMITTED));
    }

    @Test
    void managerCanDecideAnotherPersonsSubmittedClaim() {
        assertDoesNotThrow(
                () -> ClaimRules.checkCanDecide(2L, 1L, ClaimStatus.SUBMITTED));
    }

    @Test
    void approvedClaimCannotBeDecidedAgain() {
        assertThrows(ConflictException.class,
                () -> ClaimRules.checkCanDecide(2L, 1L, ClaimStatus.APPROVED));
    }

    @Test
    void rejectedClaimCannotBeDecidedAgain() {
        assertThrows(ConflictException.class,
                () -> ClaimRules.checkCanDecide(2L, 1L, ClaimStatus.REJECTED));
    }

    @Test
    void approvingAbove500000WithoutAReasonIsRefused() {
        assertThrows(BadRequestException.class,
                () -> ClaimRules.checkApprovalReason(new BigDecimal("600000"), null));
        assertThrows(BadRequestException.class,
                () -> ClaimRules.checkApprovalReason(new BigDecimal("600000"), "   "));
    }

    @Test
    void approvingAbove500000WithAReasonIsAllowed() {
        assertDoesNotThrow(
                () -> ClaimRules.checkApprovalReason(new BigDecimal("600000"), "Approved by finance"));
    }

    @Test
    void approvingExactly500000NeedsNoReason() {
        assertDoesNotThrow(
                () -> ClaimRules.checkApprovalReason(new BigDecimal("500000"), null));
    }

    @Test
    void approvingJustAbove500000NeedsAReason() {
        assertThrows(BadRequestException.class,
                () -> ClaimRules.checkApprovalReason(new BigDecimal("500000.01"), null));
    }
}