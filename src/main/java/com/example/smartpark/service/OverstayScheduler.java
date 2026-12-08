
package com.example.smartpark.service;

import com.example.smartpark.model.entity.Booking;
import com.example.smartpark.model.enums.BookingStatus;
import com.example.smartpark.model.enums.EventType;
import com.example.smartpark.repository.BookingRepository;
import com.example.smartpark.websocket.SlotEventPublisher;

import lombok.RequiredArgsConstructor;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OverstayScheduler {

    private final BookingRepository bookingRepository;
    private final EventLogService eventLogService;
    private final SlotEventPublisher eventPublisher;

    // Run every 60 seconds
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void processBookingStatuses() {

        Instant now = Instant.now();

        processOverstayBookings(now);

        processNoShowBookings(now);
    }

    // 1. Detect OVERSTAY bookings
    private void processOverstayBookings(Instant now) {

        List<Booking> bookings =
                bookingRepository.findByStatusAndEndTimeBefore(
                        BookingStatus.ACTIVE,
                        now
                );

        for (Booking booking : bookings) {

            // Recheck status before updating
            if (booking.getStatus() != BookingStatus.ACTIVE) {
                continue;
            }

            booking.setStatus(BookingStatus.OVERSTAY);

            bookingRepository.save(booking);

            eventLogService.logEvent(
                    booking,
                    booking.getSlot(),
                    null,
                    EventType.OVERSTAY,
                    "SYSTEM: Booking marked as OVERSTAY"
            );

            eventPublisher.publishAlert(
                    "OVERSTAY_ALERT",
                    booking.getId(),
                    booking.getBookingCode(),
                    booking.getSlot().getId(),
                    booking.getSlot().getCode(),
                    "Vehicle is overstaying in parking slot"
            );
        }
    }

    // 2. Detect NO_SHOW bookings
    private void processNoShowBookings(Instant now) {

        Instant cutoff = now.minus(15, ChronoUnit.MINUTES);

        List<Booking> bookings =
                bookingRepository.findByStatusAndStartTimeLessThanEqual(
                        BookingStatus.RESERVED,
                        cutoff
                );

        for (Booking booking : bookings) {

            if (booking.getStatus() != BookingStatus.RESERVED
                    || booking.getCheckedInAt() != null) {
                continue;
            }

            booking.setStatus(BookingStatus.NO_SHOW);

            bookingRepository.save(booking);

            eventLogService.logEvent(
                    booking,
                    booking.getSlot(),
                    null,
                    EventType.NO_SHOW,
                    "SYSTEM: Booking marked as NO_SHOW"
            );

            // Slot is now free for the live time window
            eventPublisher.publishSlotEvent(
                    "SLOT_FREED",
                    booking.getSlot().getId(),
                    booking.getSlot().getCode(),
                    "FREE",
                    booking.getId()
            );

            eventPublisher.publishAlert(
                    "NO_SHOW",
                    booking.getId(),
                    booking.getBookingCode(),
                    booking.getSlot().getId(),
                    booking.getSlot().getCode(),
                    "Booking expired because vehicle did not check in"
            );
        }
    }
}
