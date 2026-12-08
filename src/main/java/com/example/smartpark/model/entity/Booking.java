package com.example.smartpark.model.entity;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.smartpark.model.enums.BookingStatus;
import com.example.smartpark.model.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name= "bookings")
@Getter
@Setter
@NoArgsConstructor
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "booking_code", unique = true, nullable = false)
	private String bookingCode;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "slot_id", nullable = false)
	private ParkingSlot slot;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name ="vehicle_id", nullable = false)
	private Vehicle vehicle;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id",nullable = false)
	private User user;
	
	@Column(name = "start_time", nullable = false)
	private Instant startTime;
	
	@Column(name = "end_time",nullable = false)
	private Instant endTime;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private BookingStatus status = BookingStatus.RESERVED;
	
	@Column(name ="quoted_price",
			precision = 10,
			scale = 2)
	private BigDecimal quotedPrice;
	
	@Column(name = "checked_in_at")
	private Instant checkedInAt;
	
	@Column(name = "checked_out_at")
	private Instant checkedOutAt;
	
	@Column(name = "final_amount",
			precision = 10, scale = 2)
	private BigDecimal finalAmount;
	
	@Column(name = "penalty_amount",
			precision = 10, scale = 2)
	private BigDecimal penaltyAmount;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "payment_status")
	private PaymentStatus paymentStatus = PaymentStatus.PENDING;
	
}
