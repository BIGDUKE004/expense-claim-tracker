package com.elijah.expenseclaims.event;

import com.elijah.expenseclaims.data.models.AuditTrail;
import com.elijah.expenseclaims.data.models.Employee;
import com.elijah.expenseclaims.data.models.ExpenseClaim;
import com.elijah.expenseclaims.data.repositories.AuditTrailRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ClaimEventPublisher {

    public static final String SUBMITTED_TOPIC = "claim.submitted";
    public static final String DECIDED_TOPIC = "claim.decided";

    private static final Logger log = LoggerFactory.getLogger(ClaimEventPublisher.class);

    private final AuditTrailRepository auditTrailRepository;
    private final ObjectMapper objectMapper;

    public ClaimEventPublisher(
            AuditTrailRepository auditTrailRepository,
            ObjectMapper objectMapper) {
        this.auditTrailRepository = auditTrailRepository;
        this.objectMapper = objectMapper;
    }

    public void claimSubmitted(ExpenseClaim claim) {
        save(SUBMITTED_TOPIC, claim, claim.getEmployee().getId());
    }

    public void claimDecided(ExpenseClaim claim, Employee manager) {
        save(DECIDED_TOPIC, claim, manager.getId());
    }

    private void save(String eventType, ExpenseClaim claim, Long actedBy) {
        try {
            ClaimEvent event = new ClaimEvent(
                    claim.getId(),
                    claim.getEmployee().getId(),
                    claim.getAmount(),
                    claim.getStatus().name(),
                    actedBy,
                    claim.getDecisionReason(),
                    Instant.now());

            String json = objectMapper.writeValueAsString(event);

            auditTrailRepository.save(
                    new AuditTrail(eventType, claim.getId(), json)
            );

        } catch (Exception e) {
            log.error("Could not save {} for claim {}", eventType, claim.getId(), e);
        }
    }
}
