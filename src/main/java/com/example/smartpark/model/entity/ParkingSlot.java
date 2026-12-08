package com.example.smartpark.model.entity;

import java.math.BigDecimal;

import com.example.smartpark.model.enums.SlotStatus;
import com.example.smartpark.model.enums.SlotType;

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
@Table(name = "parking_slots")
@Getter
@Setter
@NoArgsConstructor
public class ParkingSlot {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, unique = true)
	private String code;
	
	private Integer level;
	
	private String zone;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "slot_type", nullable = false)
	private SlotType slotType;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private SlotStatus status = SlotStatus.AVAILABLE;
	
	@Column(name ="base_rate_per_hour",
			precision = 10,
			scale = 2)
	private BigDecimal baseRatePerHour;
}
