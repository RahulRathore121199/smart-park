package com.example.smartpark.service;

import java.util.List;

import com.example.smartpark.model.entity.User;



public interface UserService {

	User saveUser(User user);
	List<User> getAllUsers();
	User getUserById(Long id);
	User getUserByEmail(String email);
	void deleteUser(Long id);
	
	
}
