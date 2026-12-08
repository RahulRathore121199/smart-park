package com.example.smartpark.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.smartpark.model.entity.Booking;
import com.example.smartpark.model.enums.BookingStatus;

public interface BookingRepository extends JpaRepository<Booking, Long> {

	Optional<Booking> findByBookingCode(String bookingCode);
	
	List<Booking> findByUser_IdOrderByStartTimeDesc(Long userId);
	
	List<Booking> findByStatus(BookingStatus status);
	
	@Query("""
		    SELECT b FROM Booking b
		    WHERE b.slot.id = :slotId
		    AND b.startTime < :endTime
		    AND b.endTime > :startTime
		    AND b.status IN :statuses
		    """)
		List<Booking> findOverlappingBookings(
		        @Param("slotId") Long slotId,
		        @Param("startTime") Instant startTime,
		        @Param("endTime") Instant endTime,
		        @Param("statuses") List<BookingStatus> statuses);

	@Query("""
		    SELECT COUNT(b) > 0
		    FROM Booking b
		    WHERE b.slot.id = :slotId
		    AND b.status IN :statuses
		    AND b.startTime < :endTime
		    AND :startTime < b.endTime
		    """)
		boolean existsOverlap(
		        @Param("slotId") Long slotId,
		        @Param("startTime") Instant start,
		        @Param("endTime") Instant end,
		        @Param("statuses") Collection<BookingStatus> statuses);
	
	 	
	List<Booking> findByStatusAndEndTimeBefore(
            BookingStatus status,
            Instant time
    );

    List<Booking> findByStatusAndStartTimeLessThanEqual(
            BookingStatus status,
            Instant time
    );
		
	}
