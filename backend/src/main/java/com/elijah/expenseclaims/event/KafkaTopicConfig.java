package com.elijah.expenseclaims.event;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic claimSubmittedTopic() {
        return TopicBuilder.name(ClaimEventPublisher.SUBMITTED_TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic claimDecidedTopic() {
        return TopicBuilder.name(ClaimEventPublisher.DECIDED_TOPIC).partitions(1).replicas(1).build();
    }
}