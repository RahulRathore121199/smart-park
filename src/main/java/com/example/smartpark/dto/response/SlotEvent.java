
package com.example.smartpark.dto.response;

import java.time.Instant;

public record SlotEvent(
        String event,
        Long slotId,
        String slotCode,
        String status,
        Instant timestamp,
        Long bookingId
) {}

