

package com.example.smartpark.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.smartpark.model.entity.EventLog;
import com.example.smartpark.service.EventLogService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class EventLogController {

    private final EventLogService eventLogService;

    // GET EVENTS BY BOOKING ID
    @GetMapping("/{bookingId}/events")
    public ResponseEntity<List<EventLog>> getEventsByBooking(
            @PathVariable Long bookingId) {

        return ResponseEntity.ok(
                eventLogService.getEventsByBooking(bookingId));
    }
}