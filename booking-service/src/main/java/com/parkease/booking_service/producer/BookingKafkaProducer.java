package com.parkease.booking_service.producer;

import com.parkease.booking_service.dto.event.BookingCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingKafkaProducer {

    private static final String TOPIC = "booking-events";
    private final KafkaTemplate<Object, Object> kafkaTemplate;

    public void sendBookingCreatedEvent(BookingCreatedEvent event) {
        log.info("[KAFKA PRODUCER] Publishing BOOKING_CREATED to [{}] for bookingId={}, method={}",
                TOPIC, event.getBookingId(), event.getPaymentMethod());
        kafkaTemplate.send(TOPIC, event.getBookingId().toString(), event);
    }
}