package com.example.smartpark.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.smartpark.model.entity.ParkingSlot;
import com.example.smartpark.model.enums.SlotStatus;
import com.example.smartpark.model.enums.SlotType;

import jakarta.persistence.LockModeType;

public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {

	List<ParkingSlot> findByStatus(SlotStatus status);
	
	List<ParkingSlot> findByZoneAndStatus(String zone, SlotStatus status);
	
	List<ParkingSlot> findBySlotTypeAndStatus(
			SlotType slotType, SlotStatus status);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
	    SELECT s FROM ParkingSlot s
	    WHERE s.id = :slotId
	    """)
	Optional<ParkingSlot> findByIdForUpdate(
	        @Param("slotId") Long slotId);
}
