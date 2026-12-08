package com.example.smartpark.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.smartpark.model.entity.EventLog;

public interface EventLogRepository extends JpaRepository<EventLog, Long> {

	List<EventLog> findByBooking_IdOrderByCreatedAtDesc(
			Long bookingId);
	
	List<EventLog> findBySlot_IdOrderByCreatedAtDesc(
			Long slotId);
}
