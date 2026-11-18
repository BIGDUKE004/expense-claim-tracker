package com.elijah.expenseclaims.event;

import com.elijah.expenseclaims.data.models.AuditTrail;
import com.elijah.expenseclaims.data.repositories.AuditTrailRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AuditTrailListener {

    private final AuditTrailRepository auditTrailRepository;
    private final ObjectMapper objectMapper;

    public AuditTrailListener(AuditTrailRepository auditTrailRepository, ObjectMapper objectMapper) {
        this.auditTrailRepository = auditTrailRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = {ClaimEventPublisher.SUBMITTED_TOPIC, ClaimEventPublisher.DECIDED_TOPIC})
    public void onClaimEvent(ConsumerRecord<String, String> record) throws JsonProcessingException {
        auditTrailRepository.save(toAuditTrail(record.topic(), record.value()));
    }

    public AuditTrail toAuditTrail(String topic, String payload) throws JsonProcessingException {
        ClaimEvent event = objectMapper.readValue(payload, ClaimEvent.class);
        return new AuditTrail(topic, event.claimId(), payload);
    }
}