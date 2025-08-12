package com.connectify.backend.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.connectify.backend.entity.Role;
import com.connectify.backend.entity.User;
import com.connectify.backend.repository.RoleRepository;
import com.connectify.backend.repository.UserRepository;

@Service
public class UserService {
	
	@Autowired
	private UserRepository userRepo;
    @Autowired
	private RoleRepository roleRepo;
    
    public User saveNewUser(User user) {
    	// aggiunge il ruolo USER o lancia un eccezione se non lo trova
    	Role userRole = roleRepo.findByName(Role.RoleName.USER)
    			.orElseThrow(() -> new RuntimeException("Ruolo non trovato."));
    	Set<Role> roles = new HashSet<Role>();
    	roles.add(userRole);
    	// assegna il ruolo al nuovo utente
    	user.setRoles(roles);
    	
    	return userRepo.save(user);
    }
    
    // Recupera l'utente con username specifico
    public User getByUsername(String username) {
    	return userRepo.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("Utente non trovato"));
    }

}
