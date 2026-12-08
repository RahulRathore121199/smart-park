
package com.example.smartpark.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.smartpark.model.entity.Booking;
import com.example.smartpark.model.entity.EventLog;
import com.example.smartpark.model.entity.ParkingSlot;
import com.example.smartpark.model.entity.User;
import com.example.smartpark.model.enums.EventType;
import com.example.smartpark.repository.EventLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventLogServiceImpl implements EventLogService {

    private final EventLogRepository eventLogRepository;

    @Override
    public EventLog logEvent(
            Booking booking,
            ParkingSlot slot,
            User actor,
            EventType event,
            String details) {

        EventLog log = new EventLog();

        log.setBooking(booking);
        log.setSlot(slot);
        log.setActor(actor);
        log.setEvent(event);
        log.setDetails(details);

        return eventLogRepository.save(log);
    }

    @Override
    public List<EventLog> getEventsByBooking(Long bookingId) {

        return eventLogRepository
                .findByBooking_IdOrderByCreatedAtDesc(bookingId);
    }

    @Override
    public List<EventLog> getEventsBySlot(Long slotId) {

        return eventLogRepository
                .findBySlot_IdOrderByCreatedAtDesc(slotId);
    }
}
