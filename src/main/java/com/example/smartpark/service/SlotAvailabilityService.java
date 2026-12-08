package com.example.smartpark.service;

import java.time.Instant;
import java.util.List;

import com.example.smartpark.dto.response.AvailabilityResponse;

public interface SlotAvailabilityService {

	 List<AvailabilityResponse> findAvailableSlots(
	            Instant start,
	            Instant end,
	            String type,
	            Integer level
	    );
}
