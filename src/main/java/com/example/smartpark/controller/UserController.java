package com.example.smartpark.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.smartpark.model.entity.User;
import com.example.smartpark.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

	private final UserService userService;
	
	 @PostMapping
	    public ResponseEntity<User> registerUser(
	            @RequestBody User user) {

	        User savedUser =
	                userService.saveUser(user);

	        return ResponseEntity
	                .status(HttpStatus.CREATED)
	                .body(savedUser);
	    }

	
	@GetMapping
	public ResponseEntity<List<User>> getAllUsers(){
		
		List<User> users = userService.getAllUsers();
		
		return ResponseEntity.ok(users);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<User> getUserById(
			@PathVariable Long id){
		
		User user = userService.getUserById(id);
		
		return ResponseEntity.ok(user);
	}
	
}
