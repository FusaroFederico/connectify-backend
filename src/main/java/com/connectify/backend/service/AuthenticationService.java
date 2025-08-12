package com.connectify.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.connectify.backend.dto.AuthResponse;
import com.connectify.backend.dto.LoginRequest;
import com.connectify.backend.dto.RegisterRequest;
import com.connectify.backend.entity.User;
import com.connectify.backend.security.JwtService;

@Service
public class AuthenticationService {
	
	@Autowired
	private UserService userService;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private JwtService jwtService;
	@Autowired
	private AuthenticationManager authManager;
	
	// metodo per autenticare una LoginRequest
	public AuthResponse authenticate(LoginRequest request) {
		// crea un oggetto UsernamePasswordAuthenticationToken con le credenziali della richiesta
		// questo viene autenticato dall'authManager
		Authentication authentication = authManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword())
				);
		
		// prende il principal dall'authentication e lo wrappa come userDetails
		UserDetails userDetails =(UserDetails) authentication.getPrincipal();
		// jwtService genera il token
		String token = jwtService.generateToken(userDetails);
		
		return new AuthResponse(token);
	}
	
	// metodo per registrare un nuovo utente
	public void register(RegisterRequest request) {
		User user = new User();
		user.setUsername(request.getUsername());
		user.setEmail(request.getEmail());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		userService.saveNewUser(user);
	}
	
	// metodo per recuperare l'utente autenticato
	public User getAuthenticatedUser() {
		// ottiene l'username dell'utente autenticato dal contesto di sicurezza
		String username = SecurityContextHolder.getContext().getAuthentication().getName();
		return userService.getByUsername(username);
	}

}
