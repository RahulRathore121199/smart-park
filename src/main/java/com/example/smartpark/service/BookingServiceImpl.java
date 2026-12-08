package com.example.smartpark.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.smartpark.exception.ResourceNotFoundException;
import com.example.smartpark.exception.SlotConflictException;
import com.example.smartpark.model.entity.Booking;
import com.example.smartpark.model.entity.ParkingSlot;
import com.example.smartpark.model.entity.User;
import com.example.smartpark.model.entity.Vehicle;
import com.example.smartpark.model.enums.BookingStatus;
import com.example.smartpark.model.enums.EventType;
import com.example.smartpark.model.enums.PaymentStatus;
import com.example.smartpark.model.enums.SlotStatus;
import com.example.smartpark.repository.BookingRepository;
import com.example.smartpark.repository.ParkingSlotRepository;
import com.example.smartpark.repository.UserRepository;
import com.example.smartpark.repository.VehicleRepository;
import com.example.smartpark.websocket.SlotEventPublisher;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService{

	private final BookingRepository bookingRepository;
	private final ParkingSlotRepository slotRepository;
	private final UserRepository userRepository;
	private final VehicleRepository vehicleRepository;
	private final PricingService pricingService;
	private final EventLogService eventLogService;
	private final SlotEventPublisher eventPublisher;
	
	@Override
	@Transactional
	public Booking createBooking(Long slotId, Long vehicleId, Long userId, Instant startTime, Instant endTime) {
		
		Instant now = Instant.now();
		
		long minutes = ChronoUnit.MINUTES.between(startTime, endTime);
		
		if(startTime.isBefore(now)) {
			throw new RuntimeException(
					"Booking start time cannot be in the past");
		}
		
		if(minutes < 30 || minutes > 1440) {
			throw new RuntimeException(
					"Booking duration must be 30 minutes to 24 hours");
		}
		
		ParkingSlot slot = slotRepository
				.findByIdForUpdate(slotId)
				.orElseThrow(()->
				new RuntimeException("Slot not found"));
		
		if(slot.getStatus() != SlotStatus.AVAILABLE) {
			throw new RuntimeException("Slot is blocked");
		}
		
		User user = userRepository.findById(userId)
				.orElseThrow(()->
				new RuntimeException("User not found"));
		
		Vehicle vehicle = vehicleRepository.findById(vehicleId)
				.orElseThrow(()->
				new RuntimeException("Vehicle not found"));
		
		if (vehicle.getOwner() == null ||
			    !vehicle.getOwner().getId().equals(userId)) {

			    throw new RuntimeException(
			        "Vehicle does not belong to this user");
			}
		
		List<BookingStatus> activeStatuses = List.of(
				BookingStatus.RESERVED,
				BookingStatus.ACTIVE,
				BookingStatus.OVERSTAY
				);
		
		boolean overlap = bookingRepository.existsOverlap(
				slotId, startTime, endTime, activeStatuses);
		
		if(overlap) {
			throw new SlotConflictException(
			        "Parking slot is already booked for this time"
			    );
		}
		
		BigDecimal price = pricingService.calculatePrice(
				slot.getBaseRatePerHour(),
				startTime,
				endTime,
				0.0
				);
		
		boolean vehicleAlreadyBooked =
		        vehicleRepository.existsVehicleOverlap(
		            vehicleId,
		            startTime,
		            endTime,
		            activeStatuses
		        );

		if (vehicleAlreadyBooked) {
		    throw new SlotConflictException(
		        "Vehicle already has another booking in this time window"
		    );
		}
		
		
			
		Booking booking = new Booking();
		
		booking.setBookingCode(
				"BK-" + UUID.randomUUID()
				.toString().substring(0,8));
		
		booking.setSlot(slot);
		booking.setVehicle(vehicle);
		booking.setUser(user);
		booking.setStartTime(startTime);
		booking.setEndTime(endTime);
		booking.setStatus(BookingStatus.RESERVED);
		booking.setQuotedPrice(price);
		booking.setPaymentStatus(PaymentStatus.PENDING);
		
		Booking saved = bookingRepository.save(booking);
		
		eventPublisher.publishSlotEvent(
		        "SLOT_RESERVED",
		        saved.getSlot().getId(),
		        saved.getSlot().getCode(),
		        "RESERVED",
		        saved.getId()
		);
		
		
		eventLogService.logEvent(
				saved,
				slot,
				user,
				EventType.RESERVED,
				"Parking slot reserved"
				);
		
		
		return saved;
	}

	@Override
	public List<Booking> getAllBookings() {
		
		return bookingRepository.findAll();
	}

	@Override
	public Booking getBookingById(Long id) {
		
		return bookingRepository.findById(id)
				.orElseThrow(()->
				new ResourceNotFoundException(
	                    "Booking not found with id: " + id
		                ));
	}

	

	@Override
	public Booking checkIn(String bookingCode, Long actorId) {
		Booking booking = bookingRepository
	            .findByBookingCode(bookingCode)
	            .orElseThrow(() ->
	                new ResourceNotFoundException(
	                    "Booking not found: " + bookingCode
	                )
	            );

	    Instant now = Instant.now();

	    Instant earliestCheckIn =
	            booking.getStartTime().minus(15, ChronoUnit.MINUTES);

	    if (booking.getStatus() != BookingStatus.RESERVED) {
	        throw new SlotConflictException(
	            "Only RESERVED bookings can be checked in"
	        );
	    }

	    if (now.isBefore(earliestCheckIn)) {
	        throw new IllegalArgumentException(
	            "Check-in is allowed only 15 minutes before start time"
	        );
	    }

	    if (!now.isBefore(booking.getEndTime())) {
	        throw new SlotConflictException(
	            "Booking time has already expired"
	        );
	    }

	    User actor = userRepository.findById(actorId)
	            .orElseThrow(() ->
	                new ResourceNotFoundException(
	                    "Operator not found: " + actorId
	                )
	            );

	    booking.setStatus(BookingStatus.ACTIVE);
	    booking.setCheckedInAt(now);

	    Booking saved = bookingRepository.save(booking);

	    eventPublisher.publishSlotEvent(
	            "SLOT_OCCUPIED",
	            saved.getSlot().getId(),
	            saved.getSlot().getCode(),
	            "OCCUPIED",
	            saved.getId()
	    );
	    
	    
	    eventLogService.logEvent(
	            saved,
	            saved.getSlot(),
	            actor,
	            EventType.CHECKIN,
	            "Vehicle checked in"
	    );

	    return saved;
	}
	
	
	@Transactional
	@Override
	public Booking checkOut(Long bookingId, Long actorId) {

	    Booking booking = bookingRepository.findById(bookingId)
	            .orElseThrow(() ->
	                new ResourceNotFoundException(
	                    "Booking not found: " + bookingId
	                )
	            );

	    if (booking.getStatus() != BookingStatus.ACTIVE &&
	            booking.getStatus() != BookingStatus.OVERSTAY) {
	        throw new SlotConflictException(
	            "Only ACTIVE or OVERSTAY bookings can be checked out"
	        );
	    }

	    Instant now = Instant.now();

	    BigDecimal penalty =
	            pricingService.calculateOverstayPenalty(
	                booking.getSlot().getBaseRatePerHour(),
	                booking.getEndTime(),
	                now
	            );

	    BigDecimal finalAmount =
	            booking.getQuotedPrice().add(penalty);

	    User actor = userRepository.findById(actorId)
	            .orElseThrow(() ->
	                new ResourceNotFoundException(
	                    "Operator not found: " + actorId
	                )
	            );

	    booking.setCheckedOutAt(now);
	    booking.setPenaltyAmount(penalty);
	    booking.setFinalAmount(finalAmount);
	    booking.setStatus(BookingStatus.COMPLETED);
	    booking.setPaymentStatus(PaymentStatus.PAID);

	    Booking saved = bookingRepository.save(booking);

	    eventPublisher.publishSlotEvent(
	            "SLOT_FREED",
	            saved.getSlot().getId(),
	            saved.getSlot().getCode(),
	            "FREE",
	            saved.getId()
	    );
	    
	    
	    
	    eventLogService.logEvent(
	            saved,
	            saved.getSlot(),
	            actor,
	            EventType.CHECKOUT,
	            "Checkout completed. Penalty: " + penalty
	    );

	    return saved;
	}

	
	@Transactional
	@Override
	public Booking cancelBooking(Long bookingId, Long actorId) {

	    Booking booking = bookingRepository.findById(bookingId)
	            .orElseThrow(() ->
	                new ResourceNotFoundException(
	                    "Booking not found: " + bookingId
	                )
	            );

	    if (booking.getStatus() != BookingStatus.RESERVED) {
	        throw new SlotConflictException(
	            "Only RESERVED bookings can be cancelled"
	        );
	    }

	    Instant now = Instant.now();

	    if (!now.isBefore(booking.getStartTime())) {
	        throw new SlotConflictException(
	            "Booking cannot be cancelled after start time"
	        );
	    }

	    Duration remainingTime = Duration.between(
	            now, booking.getStartTime()
	    );

	    BigDecimal cancellationFee = BigDecimal.ZERO;

	    if (remainingTime.compareTo(Duration.ofHours(1)) <= 0) {

	        cancellationFee = booking.getQuotedPrice()
	                .multiply(new BigDecimal("0.20"))
	                .setScale(0, RoundingMode.CEILING);
	    }

	    User actor = userRepository.findById(actorId)
	            .orElseThrow(() ->
	                new ResourceNotFoundException(
	                    "User not found: " + actorId
	                )
	            );

	    booking.setPenaltyAmount(cancellationFee);
	    booking.setFinalAmount(cancellationFee);
	    booking.setStatus(BookingStatus.CANCELLED);

	    Booking saved = bookingRepository.save(booking);

	    eventPublisher.publishAlert(
	            "BOOKING_CANCELLED",
	            saved.getId(),
	            saved.getBookingCode(),
	            saved.getSlot().getId(),
	            saved.getSlot().getCode(),
	            "Booking has been cancelled"
	    );
	    
	    
	    
	    eventLogService.logEvent(
	            saved,
	            saved.getSlot(),
	            actor,
	            EventType.CANCELLED,
	            "Cancellation fee: " + cancellationFee
	    );

	    return saved;
	}
}
