package com.example.smartpark.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.smartpark.dto.response.AvailabilityResponse;
import com.example.smartpark.model.entity.ParkingSlot;
import com.example.smartpark.model.enums.SlotStatus;
import com.example.smartpark.service.ParkingSlotService;
import com.example.smartpark.service.SlotAvailabilityService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class ParkingSlotController {

	private final ParkingSlotService slotService;
	private final SlotAvailabilityService availabilityService;
	
	   @GetMapping
	   public ResponseEntity<List<ParkingSlot>> getAllSlots() {

	        return ResponseEntity.ok(
	                slotService.getAllSlots());
	    }

	    // GET SLOT BY ID
	    @GetMapping("/{id}")
	    public ResponseEntity<ParkingSlot> getSlotById(
	            @PathVariable Long id) {

	        return ResponseEntity.ok(
	                slotService.getSlotById(id));
	    }

	    // CREATE SLOT
	    @PostMapping
	    public ResponseEntity<ParkingSlot> createSlot(
	            @RequestBody ParkingSlot slot) {

	        ParkingSlot savedSlot =
	                slotService.saveSlot(slot);

	        return ResponseEntity
	                .status(HttpStatus.CREATED)
	                .body(savedSlot);
	    }

	    // UPDATE SLOT
	    @PutMapping("/{id}")
	    public ResponseEntity<ParkingSlot> updateSlot(
	            @PathVariable Long id,
	            @RequestBody ParkingSlot slot) {

	        ParkingSlot existing =
	                slotService.getSlotById(id);

	        existing.setCode(slot.getCode());
	        existing.setLevel(slot.getLevel());
	        existing.setZone(slot.getZone());
	        existing.setSlotType(slot.getSlotType());
	        existing.setBaseRatePerHour(
	                slot.getBaseRatePerHour());

	        return ResponseEntity.ok(
	                slotService.saveSlot(existing));
	    }

	    // GET SLOTS BY STORED STATUS
	    @GetMapping("/status/{status}")
	    public ResponseEntity<List<ParkingSlot>> getSlotsByStatus(
	            @PathVariable SlotStatus status) {

	        return ResponseEntity.ok(
	                slotService.getSlotsByStatus(status));
	    }

	    // BLOCK SLOT
	    @PutMapping("/{id}/block")
	    public ResponseEntity<ParkingSlot> blockSlot(
	            @PathVariable Long id) {

	        return ResponseEntity.ok(
	                slotService.blockSlot(id));
	    }

	    // UNBLOCK SLOT
	    @PutMapping("/{id}/unblock")
	    public ResponseEntity<ParkingSlot> unblockSlot(
	            @PathVariable Long id) {

	        return ResponseEntity.ok(
	                slotService.unblockSlot(id));
	    }

	    // DELETE SLOT
	    @DeleteMapping("/{id}")
	    public ResponseEntity<Void> deleteSlot(
	            @PathVariable Long id) {

	        slotService.deleteSlot(id);

	        return ResponseEntity.noContent().build();
	    }
	    
	    

@GetMapping("/available")
public ResponseEntity<List<AvailabilityResponse>> getAvailableSlots(
        @RequestParam Instant start,
        @RequestParam Instant end,
        @RequestParam(required = false) String type,
        @RequestParam(required = false) Integer level) {

    return ResponseEntity.ok(
        availabilityService.findAvailableSlots(
            start, end, type, level
        )
    );
}

}
