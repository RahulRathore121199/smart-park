package com.example.smartpark.service;

import java.util.List;

import com.example.smartpark.model.entity.Booking;
import com.example.smartpark.model.entity.EventLog;
import com.example.smartpark.model.entity.ParkingSlot;
import com.example.smartpark.model.entity.User;
import com.example.smartpark.model.enums.EventType;

public interface EventLogService {

	EventLog logEvent(Booking savedBooking, 
			ParkingSlot slot, 
			User actor, 
			EventType event, 
			String details);
	
	List<EventLog> getEventsByBooking(Long bookingId);
	
	List<EventLog> getEventsBySlot(Long slotId);

}
