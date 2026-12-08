package com.example.smartpark.service;

import java.util.List;

import com.example.smartpark.model.entity.ParkingSlot;
import com.example.smartpark.model.enums.SlotStatus;

public interface ParkingSlotService {

	ParkingSlot saveSlot(ParkingSlot slot);
	List<ParkingSlot> getAllSlots();
	ParkingSlot getSlotById(Long id);
	List<ParkingSlot> getSlotsByStatus(SlotStatus status);
	ParkingSlot blockSlot(Long id);
	ParkingSlot unblockSlot(Long id);
	void deleteSlot(Long id);
}
