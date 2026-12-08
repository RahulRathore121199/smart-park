package com.example.smartpark.dto.response;

import java.math.BigDecimal;

public record AvailabilityResponse (
		 Long slotId,
	        String code,
	        Integer level,
	        String zone,
	        String slotType,
	        BigDecimal baseRatePerHour
		)  {}
