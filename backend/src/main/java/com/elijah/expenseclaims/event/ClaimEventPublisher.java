package com.elijah.expenseclaims.event;

import com.elijah.expenseclaims.data.models.Employee;
import com.elijah.expenseclaims.data.models.ExpenseClaim;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ClaimEventPublisher {

    public static final String SUBMITTED_TOPIC = "claim.submitted";
    public static final String DECIDED_TOPIC = "claim.decided";

    private static final Logger log = LoggerFactory.getLogger(ClaimEventPublisher.class);

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void claimSubmitted(ExpenseClaim claim) {
        send(SUBMITTED_TOPIC, claim, claim.getEmployee().getId());
    }

    public void claimDecided(ExpenseClaim claim, Employee manager) {
        send(DECIDED_TOPIC, claim, manager.getId());
    }

    private void send(String topic, ExpenseClaim claim, Long actedBy) {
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
            kafkaTemplate.send(topic, String.valueOf(claim.getId()), json);
        } catch (Exception e) {
            log.error("Could not publish {} for claim {}", topic, claim.getId(), e);
        }
    }
}