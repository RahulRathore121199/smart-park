package com.example.smartpark.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.smartpark.model.entity.User;
import com.example.smartpark.model.entity.Vehicle;
import com.example.smartpark.repository.UserRepository;
import com.example.smartpark.repository.VehicleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService{

	private final VehicleRepository vehicleRepository;
	private final UserRepository userRepository;
	
	@Override
	public Vehicle registerVehicle(Vehicle vehicle) {
		if(vehicleRepository.findByPlateNumber(vehicle.getPlateNumber())
			.isPresent()){
		throw new RuntimeException("Vehicle already registered");		
			}
		
		Long ownerId = vehicle.getOwner().getId();
		
		User owner = userRepository.findById(ownerId)
				.orElseThrow(()->
				new RuntimeException("Owner not found"));
		vehicle.setOwner(owner);
		return vehicleRepository.save(vehicle);
	}

	@Override
	public List<Vehicle> getAllVehicles() {
		
		return vehicleRepository.findAll();
	}

	@Override
	public Vehicle getVehicleById(Long id) {
		
		return vehicleRepository.findById(id)
				.orElseThrow(()->
				new RuntimeException("Vehicle not found"));
	}

	@Override
	public List<Vehicle> getVehiclesByOwner(Long ownerId) {
		
		return vehicleRepository.findByOwner_Id(ownerId);
	}

	@Override
	public void deleteVehicle(Long id) {
		Vehicle vehicle = getVehicleById(id);
		vehicleRepository.delete(vehicle);
		
	}

}
