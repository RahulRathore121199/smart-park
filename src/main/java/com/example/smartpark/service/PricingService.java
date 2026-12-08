package com.example.smartpark.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.example.smartpark.dto.response.PricingQuoteResponse;
import com.example.smartpark.model.entity.PricingRule;

public interface PricingService {

	BigDecimal calculatePrice(
			BigDecimal baseRate,
			Instant startTime,
			Instant endTime,
			double occupancyPercentage);
	
	BigDecimal calculateOverstayPenalty(
			BigDecimal baseRate,
			Instant actualCheckout,
			Instant bookedEndTime);
	
	PricingQuoteResponse getQuote(
            Long slotId,
            Instant start,
            Instant end);

    List<PricingRule> getAllRules();

    PricingRule updateRule(PricingRule rule);
	


}
