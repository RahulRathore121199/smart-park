
package com.example.smartpark.dto.response;

import java.math.BigDecimal;

public record PricingQuoteResponse(
        BigDecimal baseAmount,
        BigDecimal occupancyMultiplier,
        BigDecimal peakMultiplier,
        BigDecimal weekendMultiplier,
        BigDecimal totalAmount
) {}