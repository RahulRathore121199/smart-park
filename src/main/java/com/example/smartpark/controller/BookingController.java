

package com.example.smartpark.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.smartpark.dto.request.BookingRequest;
import com.example.smartpark.dto.request.CheckInRequest;
import com.example.smartpark.dto.response.BookingResponse;
import com.example.smartpark.mapper.BookingMapper;
import com.example.smartpark.model.entity.Booking;
import com.example.smartpark.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class BookingController {

    private final BookingService bookingService;
	private BookingMapper bookingMapper;

    // CREATE BOOKING
    @PostMapping
    public ResponseEntity<Booking> createBooking(
            @Valid @RequestBody BookingRequest request) {

        Booking booking = bookingService.createBooking(
                request.slotId(),
                request.vehicleId(),
                request.userId(),
                request.start(),
                request.end()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(booking);
    }

    // GET ALL BOOKINGS
    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {

        return ResponseEntity.ok(
                bookingService.getAllBookings());
    }

    // GET BOOKING BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                bookingService.getBookingById(id));
    }

    
    
    
    
    @PostMapping("/checkin")
    public ResponseEntity<BookingResponse> checkIn(
            @Valid @RequestBody CheckInRequest request,
            @RequestHeader("X-User-Id") Long actorId) {

        Booking booking = bookingService.checkIn(
                request.bookingCode(),
                actorId
        );

        return ResponseEntity.ok(
        		bookingMapper.toResponse(booking)
        );
    }
    
    
    @PostMapping("/{id}/checkout")
    public ResponseEntity<BookingResponse> checkOut(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long actorId) {

        Booking booking = bookingService.checkOut(id, actorId);

        return ResponseEntity.ok(
                bookingMapper.toResponse(booking)
        );
    }
    
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long actorId) {

        Booking booking = bookingService.cancelBooking(id, actorId);

        return ResponseEntity.ok(
                bookingMapper.toResponse(booking)
        );
    }
    
}