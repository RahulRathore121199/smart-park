
package com.example.smartpark.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.smartpark.dto.response.PricingQuoteResponse;
import com.example.smartpark.model.entity.PricingRule;
import com.example.smartpark.service.PricingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pricing")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class PricingController {

    private final PricingService pricingService;

    // GET PRICE QUOTE
    @GetMapping("/quote")
    public ResponseEntity<PricingQuoteResponse> getQuote(
            @RequestParam Long slotId,
            @RequestParam Instant start,
            @RequestParam Instant end) {

        PricingQuoteResponse quote =
                pricingService.getQuote(slotId, start, end);

        return ResponseEntity.ok(quote);
    }

    // GET ALL PRICING RULES
    @GetMapping("/rules")
    public ResponseEntity<List<PricingRule>> getAllRules() {

        return ResponseEntity.ok(
                pricingService.getAllRules());
    }

    // UPDATE PRICING RULES
    @PutMapping("/rules")
    public ResponseEntity<PricingRule> updateRule(
            @RequestBody PricingRule rule) {

        return ResponseEntity.ok(
                pricingService.updateRule(rule));
    }
}