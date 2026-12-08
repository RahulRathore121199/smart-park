
	
package com.example.smartpark.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record BookingRequest(

        @NotNull(message = "Slot ID is required")
        Long slotId,

        @NotNull(message = "Vehicle ID is required")
        Long vehicleId,

        @NotNull(message = "User ID is required")
        Long userId,

        @NotNull(message = "Start time is required")
        Instant start,

        @NotNull(message = "End time is required")
        Instant end

) {}
