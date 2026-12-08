
package com.example.smartpark.dto.response;

import java.time.Instant;

public record AlertEvent(
        String event,
        Long bookingId,
        String bookingCode,
        Long slotId,
        String slotCode,
        String message,
        Instant timestamp
) {}

