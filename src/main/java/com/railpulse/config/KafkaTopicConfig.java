package com.railpulse.config;

import com.railpulse.common.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import java.time.Duration;

@Configuration
public class KafkaTopicConfig {

    @Value("${railpulse.kafka.topics.replicas:1}")
    private int defaultReplicas;

    @Value("${railpulse.kafka.topics.min-insync-replicas:1}")
    private String minInSyncReplicas;

    @Bean
    public NewTopic trainTelemetryTopic() {
        return buildStandardTopic(KafkaTopics.TRAIN_TELEMETRY, 6, Duration.ofDays(3));
    }

    @Bean
    public NewTopic scheduleUpdatesTopic() {
        return buildStandardTopic(KafkaTopics.SCHEDULE_UPDATES, 4, Duration.ofDays(7));
    }

    @Bean
    public NewTopic passengerAdvisoriesTopic() {
        return buildStandardTopic(KafkaTopics.PASSENGER_ADVISORIES, 4, Duration.ofDays(1));
    }

    @Bean
    public NewTopic safetyAlertsTopic() {
        return buildStandardTopic(KafkaTopics.SAFETY_ALERTS, 3, Duration.ofDays(14));
    }

    @Bean
    public NewTopic crewShiftsTopic() {
        return buildStandardTopic(KafkaTopics.CREW_SHIFTS, 3, Duration.ofDays(14));
    }

    @Bean
    public NewTopic expressPriorityTopic() {
        return buildStandardTopic(KafkaTopics.EXPRESS_PRIORITY, 2, Duration.ofDays(3));
    }

    @Bean
    public NewTopic telemetryDltTopic() {
        return buildStandardTopic(KafkaTopics.TELEMETRY_DLT, 2, Duration.ofDays(14));
    }

    private NewTopic buildStandardTopic(String name, int partitions, Duration retention) {
        return TopicBuilder.name(name)
                .partitions(partitions)
                .replicas(defaultReplicas)
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.RETENTION_MS_CONFIG, String.valueOf(retention.toMillis()))
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, minInSyncReplicas)
                .build();
    }
}
