package com.elijah.expenseclaims.events;

import com.elijah.expenseclaims.data.models.AuditTrail;
import com.elijah.expenseclaims.event.AuditTrailListener;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuditTrailListenerTest {

    private final AuditTrailListener listener =
            new AuditTrailListener(null, new ObjectMapper().findAndRegisterModules());

    @Test
    void submittedEventBecomesAnAuditRow() throws Exception {
        String payload = """
                {"claimId": 7, "employeeId": 2, "amount": 20000, "status": "SUBMITTED",
                 "actedBy": 2, "reason": null, "occurredAt": "2026-11-18T10:00:00Z"}
                """;

        AuditTrail row = listener.toAuditTrail("claim.submitted", payload);

        assertEquals("claim.submitted", row.getEventType());
        assertEquals(7L, row.getClaimId());
        assertEquals(payload, row.getPayload());
    }

    @Test
    void decidedEventKeepsTheClaimId() throws Exception {
        String payload = """
                {"claimId": 9, "employeeId": 2, "amount": 600000, "status": "APPROVED",
                 "actedBy": 1, "reason": "Approved by finance", "occurredAt": "2026-11-18T11:00:00Z"}
                """;

        AuditTrail row = listener.toAuditTrail("claim.decided", payload);

        assertEquals("claim.decided", row.getEventType());
        assertEquals(9L, row.getClaimId());
    }

    @Test
    void brokenJsonIsRefused() {
        assertThrows(JsonProcessingException.class,
                () -> listener.toAuditTrail("claim.decided", "not json"));
    }
}