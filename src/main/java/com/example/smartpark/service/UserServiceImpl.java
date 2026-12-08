package com.example.smartpark.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.smartpark.model.entity.User;
import com.example.smartpark.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{

	private final UserRepository userRepository;
	
	@Override
	public User saveUser(User user) {
		if(userRepository.existsByEmail(user.getEmail())) {
			throw new RuntimeException("Email already exists");
		}
		
		return userRepository.save(user);
	}

	@Override
	public List<User> getAllUsers() {
		
		return userRepository.findAll();
	}

	@Override
	public User getUserById(Long id) {
		
		return userRepository.findById(id)
				.orElseThrow(()->
				new RuntimeException("User not found"));
	}
	
	@Override
	public User getUserByEmail(String email) {
		
		return userRepository.findByEmail(email)
				.orElseThrow(()->
				new RuntimeException("User not found"));
	}

	@Override
	public void deleteUser(Long id) {
		User user = getUserById(id);
		userRepository.delete(user);
	}

}
