package com.example.smartpark.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.smartpark.model.entity.PricingRule;
import com.example.smartpark.model.enums.RuleType;

public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {

	List<PricingRule> findByActiveTrue();
	
	List<PricingRule> findByRuleTypeAndActiveTrue(RuleType ruleType);
	
}
