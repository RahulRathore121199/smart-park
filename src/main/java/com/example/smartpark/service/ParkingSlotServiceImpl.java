package com.example.smartpark.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.smartpark.model.entity.ParkingSlot;
import com.example.smartpark.model.enums.SlotStatus;
import com.example.smartpark.repository.ParkingSlotRepository;
import com.example.smartpark.websocket.SlotEventPublisher;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParkingSlotServiceImpl implements ParkingSlotService{

	private final ParkingSlotRepository slotRepository;
	private final SlotEventPublisher eventPublisher;
	
	@Override
	public ParkingSlot saveSlot(ParkingSlot slot) {

	    if (slot.getCode() == null ||
	        slot.getCode().isBlank()) {

	        throw new RuntimeException("Slot code is required");
	    }

	    if (slot.getSlotType() == null) {
	        throw new RuntimeException("Slot type is required");
	    }

	    if (slot.getStatus() == null) {
	        slot.setStatus(SlotStatus.AVAILABLE);
	    }

	    return slotRepository.save(slot);
	}

	@Override
	public List<ParkingSlot> getAllSlots() {
		
		return slotRepository.findAll();
	}

	@Override
	public ParkingSlot getSlotById(Long id) {
		
		return slotRepository.findById(id)
				.orElseThrow(()->
				new RuntimeException("Parking Slot not found"));
	}

	@Override
	public List<ParkingSlot> getSlotsByStatus(SlotStatus status) {
		
		return slotRepository.findByStatus(status);
	}

	@Override
	public ParkingSlot blockSlot(Long id) {
		
	ParkingSlot slot = getSlotById(id);
	
	slot.setStatus(SlotStatus.BLOCKED);
	
	eventPublisher.publishSlotEvent(
	        "SLOT_BLOCKED",
	        slot.getId(),
	        slot.getCode(),
	        "BLOCKED",
	        null
	);
	
	
	return slotRepository.save(slot);
	}

	@Override
	public ParkingSlot unblockSlot(Long id) {
		
		ParkingSlot slot = getSlotById(id);
		
		slot.setStatus(SlotStatus.AVAILABLE);
		
		eventPublisher.publishSlotEvent(
		        "SLOT_BLOCKED",
		        slot.getId(),
		        slot.getCode(),
		        "BLOCKED",
		        null
		);
		
		return slotRepository.save(slot);
	}

	@Override
	public void deleteSlot(Long id) {
		
		ParkingSlot slot = getSlotById(id);
		
		slotRepository.delete(slot);
		
	}

}
