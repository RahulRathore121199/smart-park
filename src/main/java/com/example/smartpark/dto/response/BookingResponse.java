
package com.example.smartpark.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record BookingResponse(
        Long id,
        String bookingCode,
        Long slotId,
        String slotCode,
        String vehiclePlateNumber,
        Long userId,
        String userName,
        Instant startTime,
        Instant endTime,
        String status,
        BigDecimal quotedPrice,
        BigDecimal finalAmount,
        String paymentStatus
) {}

