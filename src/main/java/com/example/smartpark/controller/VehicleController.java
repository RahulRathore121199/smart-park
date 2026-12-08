package com.example.smartpark.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.smartpark.model.entity.Vehicle;
import com.example.smartpark.service.VehicleService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class VehicleController {

	private final VehicleService vehicleService;
	
	@GetMapping
	public ResponseEntity<List<Vehicle>> getAllVehicles(){
		
		return ResponseEntity.ok(vehicleService.getAllVehicles());
	}
	
	@PostMapping
	public ResponseEntity<Vehicle> registerVehicle(
			@RequestBody Vehicle vehicle){
		
		Vehicle savedVehicle = vehicleService.registerVehicle(vehicle);

		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(savedVehicle);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Vehicle> getVehicleById(
			@PathVariable Long id){
		
		return ResponseEntity.ok(
				vehicleService.getVehicleById(id));
	}
	
	@GetMapping("/owner/{ownerId}")
	public ResponseEntity<List<Vehicle>> getVehiclesByOwner(
			@PathVariable Long ownerId){
		
		return ResponseEntity.ok(
				vehicleService.getVehiclesByOwner(ownerId));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteVehicle(
			@PathVariable Long id){
		
		vehicleService.deleteVehicle(id);
		
		return ResponseEntity.noContent().build();
	}
}
