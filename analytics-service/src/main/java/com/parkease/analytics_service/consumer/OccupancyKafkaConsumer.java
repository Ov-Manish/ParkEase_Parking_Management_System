package com.parkease.analytics_service.consumer;


import com.parkease.analytics_service.dto.events.OccupancyEvent;
import com.parkease.analytics_service.entity.OccupancyLog;
import com.parkease.analytics_service.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class OccupancyKafkaConsumer {

    private final AnalyticsService analyticsService;
    private final RestTemplate restTemplate;

    @KafkaListener(topics = "occupancy-events" , groupId = "analytics-group")
    public void consumerOccupancyEvent(OccupancyEvent event){
        log.info("Received Kafka occupancy-event: lotId={}, eventType={}", event.getLotId(), event.getEventType());

        int totalSpots = 0;
        int availableSpots = 0;
        try {
            String url = "http://parkinglot-service/api/v1/lots/" + event.getLotId();
            ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(
                    url, HttpMethod.GET, null, new ParameterizedTypeReference<Map<String, Object>>() {});
            if (resp.getBody() != null) {
                Object totalObj = resp.getBody().get("totalSpots");
                Object availObj = resp.getBody().get("availableSpots");
                if (totalObj instanceof Number n) totalSpots = n.intValue();
                if (availObj instanceof Number n) availableSpots = n.intValue();
            }
        } catch (Exception e) {
            log.warn("Could not fetch live lot inventory for {}: {}", event.getLotId(), e.getMessage());
        }

        // Create and save occupancy log snapshot
        OccupancyLog logEntry = OccupancyLog.builder()
                .lotId(event.getLotId())
                .spotId(event.getSpotId())
                .vehicleType(event.getVehicleType())
                .timestamp(event.getTimestamp())
                .totalSpots(totalSpots)
                .availableSpots(availableSpots)
                .build();

        analyticsService.logOccupancy(logEntry);
        log.info("Successfully persisted automated snapshot from Kafka event!");
    }
}
