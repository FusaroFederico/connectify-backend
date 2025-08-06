package com.connectify.backend.security;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.connectify.backend.entity.User;

@SuppressWarnings("serial")
public class UserDetailsImplementation implements UserDetails {
	
	private final Long id;
	private final String username;
	private final String password;
	private final Set<GrantedAuthority> authorities;
	
	public UserDetailsImplementation(User user) {
		this.id = user.getId();
		this.username = user.getUsername();
		this.password = user.getPassword();
		this.authorities = new HashSet<>();
		
		user.getRoles().forEach(role -> 
					authorities.add(new SimpleGrantedAuthority(role.getName().name()))
					);
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
		return username;
	}
	
	public Long getId() {
		return id;
	}
	
	// Metodi per gestire lo stato dell'account

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}
