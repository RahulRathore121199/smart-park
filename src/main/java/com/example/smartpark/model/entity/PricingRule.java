package com.example.smartpark.model.entity;

import java.math.BigDecimal;

import com.example.smartpark.model.enums.RuleType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pricing_rules")
@Getter
@Setter
@NoArgsConstructor
public class PricingRule {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String name;
	
	private boolean active = true;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "rule_type",nullable = false)
	private RuleType ruleType;
	
	private BigDecimal threshold;
	
	@Column(name = "start_hour")
	private Integer startHour;
	
	@Column(name = "end_hour")
	private Integer endHour;
	
	@Column(precision = 5, scale = 2)
	private BigDecimal multiplier;
	
	@Column(name = "overstay_multiplier",
			precision= 5, scale = 2)
	private BigDecimal overstayMultiplier;
}
