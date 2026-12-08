package com.example.smartpark.service;

import java.time.Instant;
import java.util.List;

import com.example.smartpark.model.entity.Booking;

public interface BookingService {

	 Booking createBooking(
	            Long slotId,
	            Long vehicleId,
	            Long userId,
	            Instant startTime,
	            Instant endTime);

	    List<Booking> getAllBookings();

	    Booking getBookingById(Long id);
	    
	    Booking checkIn(String bookingCode, Long actorId);

		Booking checkOut(Long bookingId, Long actorId);
		
		Booking cancelBooking(Long bookingId, Long actorId);
		
}
