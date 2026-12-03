package com.parkease.booking_service.consumer;

import com.parkease.booking_service.client.SpotClient;
import com.parkease.booking_service.dto.event.PaymentSagaEvent;
import com.parkease.booking_service.enums.BookingStatus;
import com.parkease.booking_service.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentKafkaConsumer {

    private final BookingRepository bookingRepository;
    private final SpotClient spotClient;
    @Transactional
    @KafkaListener(topics = "payment-events", groupId = "booking-group")
    public void onPaymentEvent(PaymentSagaEvent event){
        log.info("[SAGA CONSUMER] Received {} for bookingId={}", event.getStatus(), event.getBookingId());

        bookingRepository.findById(event.getBookingId()).ifPresent(booking -> {
            if ("COMPLETED".equalsIgnoreCase(event.getStatus())){
                booking.setPaymentStatus("PAID");
                if (booking.getStatus() == BookingStatus.PAYMENT_PENDING){
                    booking.setStatus(BookingStatus.CONFIRMED);
                }
            }else if ("REFUNDED".equalsIgnoreCase(event.getStatus())){
                booking.setPaymentStatus("REFUNDED");
            }else if ("FAILED".equalsIgnoreCase(event.getStatus())) {
                booking.setPaymentStatus("FAILED");
                if (booking.getStatus() == BookingStatus.PAYMENT_PENDING) {
                    booking.setStatus(BookingStatus.CANCELLED);
                    booking.setCancellationReason("Auto-cancelled: async payment failed");
                    spotClient.updateSpotStatus(booking.getSpotId(), "AVAILABLE", null);
                }
            }

            bookingRepository.save(booking);
            log.info("[SAGA] Updated booking {} paymentStatus -> {}", booking.getBookingReference(), booking.getPaymentStatus());
        });
    }

}
