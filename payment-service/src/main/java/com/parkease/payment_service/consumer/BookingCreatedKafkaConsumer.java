package com.parkease.payment_service.consumer;

import com.parkease.payment_service.dto.event.BookingCreatedEvent;
import com.parkease.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingCreatedKafkaConsumer {

    private final PaymentService paymentService;

    @KafkaListener(
            topics = "booking-events",
            groupId = "payment-group",
            properties = {"spring.json.value.default.type=com.parkease.payment_service.dto.event.BookingCreatedEvent"}
    )
    public void onBookingCreated(BookingCreatedEvent event) {
        log.info("[SAGA CONSUMER] Received booking-events for bookingId={}, method={}",
                event.getBookingId(), event.getPaymentMethod());
        paymentService.processBookingPaymentAsync(event);
    }
}