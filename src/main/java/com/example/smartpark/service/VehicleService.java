package com.example.smartpark.service;

import java.util.List;

import com.example.smartpark.model.entity.Vehicle;

public interface VehicleService {

	Vehicle registerVehicle(Vehicle vehicle);
	List<Vehicle> getAllVehicles();
	Vehicle getVehicleById(Long id);
	List<Vehicle> getVehiclesByOwner(Long ownerId);
	void deleteVehicle(Long id);
}
