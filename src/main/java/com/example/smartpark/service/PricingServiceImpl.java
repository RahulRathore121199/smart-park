
package com.example.smartpark.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.smartpark.dto.response.PricingQuoteResponse;
import com.example.smartpark.model.entity.ParkingSlot;
import com.example.smartpark.model.entity.PricingRule;
import com.example.smartpark.repository.ParkingSlotRepository;
import com.example.smartpark.repository.PricingRuleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PricingServiceImpl implements PricingService {

    private final PricingRuleRepository pricingRuleRepository;
    private final ParkingSlotRepository parkingSlotRepository;

    // 1. CALCULATE PARKING PRICE

    @Override
    public BigDecimal calculatePrice(
            BigDecimal baseRate,
            Instant startTime,
            Instant endTime,
            double occupancyPercentage) {

        long minutes = ChronoUnit.MINUTES.between(
                startTime, endTime);

        if (minutes <= 0) {
            throw new IllegalArgumentException(
                    "End time must be after start time");
        }

        BigDecimal hours = BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 4,
                        RoundingMode.CEILING);

        BigDecimal occupancyMultiplier;

        if (occupancyPercentage < 40) {
            occupancyMultiplier = new BigDecimal("0.8");
        } else if (occupancyPercentage <= 70) {
            occupancyMultiplier = new BigDecimal("1.0");
        } else if (occupancyPercentage <= 90) {
            occupancyMultiplier = new BigDecimal("1.5");
        } else {
            occupancyMultiplier = new BigDecimal("2.0");
        }

        LocalDateTime start = LocalDateTime.ofInstant(
                startTime, ZoneOffset.UTC);

        BigDecimal timeMultiplier = BigDecimal.ONE;

        int hour = start.getHour();

        if ((hour >= 8 && hour < 11)
                || (hour >= 17 && hour < 21)) {
            timeMultiplier = new BigDecimal("1.2");
        }

        BigDecimal weekendMultiplier = BigDecimal.ONE;

        DayOfWeek day = start.getDayOfWeek();

        if (day == DayOfWeek.SATURDAY
                || day == DayOfWeek.SUNDAY) {
            weekendMultiplier = new BigDecimal("1.1");
        }

        return baseRate
                .multiply(hours)
                .multiply(occupancyMultiplier)
                .multiply(timeMultiplier)
                .multiply(weekendMultiplier)
                .setScale(0, RoundingMode.CEILING);
    }


    // 2. CALCULATE OVERSTAY PENALTY

    @Override
    public BigDecimal calculateOverstayPenalty(
            BigDecimal baseRate,
            Instant actualCheckout,
            Instant bookedEndTime) {

        if (!actualCheckout.isAfter(bookedEndTime)) {
            return BigDecimal.ZERO;
        }

        long extraSeconds = Duration.between(
                bookedEndTime,
                actualCheckout
        ).getSeconds();

        long extraHours = (long) Math.ceil(
                extraSeconds / 3600.0
        );

        return baseRate
                .multiply(BigDecimal.valueOf(extraHours))
                .multiply(new BigDecimal("1.5"))
                .setScale(0, RoundingMode.CEILING);
    }


    // 3. GET PRICE QUOTE

    @Override
    public PricingQuoteResponse getQuote(
            Long slotId,
            Instant start,
            Instant end) {

        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException(
                    "Invalid booking start or end time");
        }

        // Find parking slot
        ParkingSlot slot = parkingSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException(
                        "Parking slot not found with id: " + slotId));

        // Get base rate
        BigDecimal baseRate = slot.getBaseRatePerHour();

        // Calculate booking hours
        long minutes = ChronoUnit.MINUTES.between(start, end);

        BigDecimal hours = BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 4,
                        RoundingMode.CEILING);

        // Base amount
        BigDecimal baseAmount = baseRate
                .multiply(hours);

        // Current implementation uses 0% occupancy
        // Replace this with actual occupancy calculation later.
        double occupancyPercentage = 0.0;

        BigDecimal occupancyMultiplier;

        if (occupancyPercentage < 40) {
            occupancyMultiplier = new BigDecimal("0.8");
        } else if (occupancyPercentage <= 70) {
            occupancyMultiplier = new BigDecimal("1.0");
        } else if (occupancyPercentage <= 90) {
            occupancyMultiplier = new BigDecimal("1.5");
        } else {
            occupancyMultiplier = new BigDecimal("2.0");
        }

        // Peak hour multiplier
        LocalDateTime startDateTime = LocalDateTime.ofInstant(
                start, ZoneOffset.UTC);

        int hour = startDateTime.getHour();

        BigDecimal peakMultiplier = BigDecimal.ONE;

        if ((hour >= 8 && hour < 11)
                || (hour >= 17 && hour < 21)) {

            peakMultiplier = new BigDecimal("1.2");
        }

        // Weekend multiplier
        BigDecimal weekendMultiplier = BigDecimal.ONE;

        DayOfWeek day = startDateTime.getDayOfWeek();

        if (day == DayOfWeek.SATURDAY
                || day == DayOfWeek.SUNDAY) {

            weekendMultiplier = new BigDecimal("1.1");
        }

        // Calculate final amount using existing method
        BigDecimal totalAmount = calculatePrice(
                baseRate,
                start,
                end,
                occupancyPercentage
        );

        return new PricingQuoteResponse(
                baseAmount.setScale(2, RoundingMode.CEILING),
                occupancyMultiplier,
                peakMultiplier,
                weekendMultiplier,
                totalAmount
        );
    }


    // 4. GET ALL PRICING RULES

    @Override
    public List<PricingRule> getAllRules() {

        return pricingRuleRepository.findAll();
    }


    // 5. UPDATE PRICING RULE

    @Override
    @Transactional
    public PricingRule updateRule(PricingRule rule) {

        if (rule.getId() == null) {
            throw new IllegalArgumentException(
                    "Pricing rule ID is required");
        }

        PricingRule existingRule =
                pricingRuleRepository.findById(rule.getId())
                        .orElseThrow(() -> new RuntimeException(
                                "Pricing rule not found with id: "
                                        + rule.getId()));

        existingRule.setName(rule.getName());
        existingRule.setActive(rule.isActive());
        existingRule.setRuleType(rule.getRuleType());
        existingRule.setThreshold(rule.getThreshold());
        existingRule.setStartHour(rule.getStartHour());
        existingRule.setEndHour(rule.getEndHour());
        existingRule.setMultiplier(rule.getMultiplier());
        existingRule.setOverstayMultiplier(
                rule.getOverstayMultiplier());

        return pricingRuleRepository.save(existingRule);
    }
}
