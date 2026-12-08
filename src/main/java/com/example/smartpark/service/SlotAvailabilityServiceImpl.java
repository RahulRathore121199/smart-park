
package com.example.smartpark.service;

import com.example.smartpark.dto.response.AvailabilityResponse;
import com.example.smartpark.exception.ResourceNotFoundException;
import com.example.smartpark.model.entity.ParkingSlot;
import com.example.smartpark.model.enums.BookingStatus;
import com.example.smartpark.model.enums.SlotStatus;
import com.example.smartpark.repository.BookingRepository;
import com.example.smartpark.repository.ParkingSlotRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SlotAvailabilityServiceImpl
        implements SlotAvailabilityService {

    private final ParkingSlotRepository slotRepository;
    private final BookingRepository bookingRepository;

    private static final Set<BookingStatus> ACTIVE_STATUSES =
            Set.of(
                BookingStatus.RESERVED,
                BookingStatus.ACTIVE,
                BookingStatus.OVERSTAY
            );

    @Override
    public List<AvailabilityResponse> findAvailableSlots(
            Instant start,
            Instant end,
            String type,
            Integer level) {

        if (start == null || end == null ||
                !start.isBefore(end)) {
            throw new IllegalArgumentException(
                "Valid start and end times are required"
            );
        }

        return slotRepository.findByStatus(SlotStatus.AVAILABLE)
                .stream()
                .filter(slot ->
                    type == null ||
                    slot.getSlotType().name().equalsIgnoreCase(type)
                )
                .filter(slot ->
                    level == null ||
                    slot.getLevel().equals(level)
                )
                .filter(slot ->
                    !bookingRepository.existsOverlap(
                        slot.getId(), start, end, ACTIVE_STATUSES
                    )
                )
                .map(slot -> new AvailabilityResponse(
                    slot.getId(),
                    slot.getCode(),
                    slot.getLevel(),
                    slot.getZone(),
                    slot.getSlotType().name(),
                    slot.getBaseRatePerHour()
                ))
                .toList();
    }
}


