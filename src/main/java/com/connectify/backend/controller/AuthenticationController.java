package com.connectify.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.connectify.backend.dto.AuthResponse;
import com.connectify.backend.dto.LoginRequest;
import com.connectify.backend.dto.MessageResponse;
import com.connectify.backend.dto.RegisterRequest;
import com.connectify.backend.service.AuthenticationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("api/auth")
public class AuthenticationController {
	
	@Autowired
	private AuthenticationService authService;
	
	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request){
		authService.register(request);
		return new ResponseEntity<>(new MessageResponse("Utente registrato correttamente."), HttpStatus.OK);
	}

	@PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }
}
