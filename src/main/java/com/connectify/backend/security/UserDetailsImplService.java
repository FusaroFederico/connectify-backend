package com.connectify.backend.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.connectify.backend.entity.User;
import com.connectify.backend.repository.UserRepository;

@Service
public class UserDetailsImplService implements UserDetailsService {
	
	@Autowired
	private UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
		User user = userRepository.findByUsername(usernameOrEmail)
				.orElseGet(() -> userRepository.findByEmail(usernameOrEmail)
					.orElseThrow(() -> new UsernameNotFoundException("Utente non trovato con username o password: " + usernameOrEmail)));
		return new UserDetailsImplementation(user);
	}

}
