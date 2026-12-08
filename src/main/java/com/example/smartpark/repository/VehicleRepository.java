package com.example.smartpark.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.smartpark.model.entity.Vehicle;
import com.example.smartpark.model.enums.BookingStatus;

import jakarta.persistence.LockModeType;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

	Optional<Vehicle> findByPlateNumber(String plateNumber);
	
	List<Vehicle> findByOwner_Id(Long ownerId);


@Query("""
    SELECT COUNT(b) > 0
    FROM Booking b
    WHERE b.vehicle.id = :vehicleId
    AND b.status IN :statuses
    AND b.startTime < :end
    AND :start < b.endTime
""")
boolean existsVehicleOverlap(
        @Param("vehicleId") Long vehicleId,
        @Param("start") Instant start,
        @Param("end") Instant end,
        @Param("statuses") Collection<BookingStatus> statuses
);

@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT v FROM Vehicle v WHERE v.id = :id")
Optional<Vehicle> findByIdForUpdate(
        @Param("id") Long id
);


}
