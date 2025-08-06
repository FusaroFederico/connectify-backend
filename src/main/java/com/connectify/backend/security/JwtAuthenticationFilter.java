package com.connectify.backend.security;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter{
	
	private final JwtService jwtService;
	private final UserDetailsImplService userDetailsImplService;
	private final HandlerExceptionResolver handlerExceptionResolver;
	
	public JwtAuthenticationFilter(JwtService jwtService, UserDetailsImplService userDetailsImplService, HandlerExceptionResolver handlerExceptionResolver) {
		this.jwtService = jwtService;
		this.userDetailsImplService = userDetailsImplService;
		this.handlerExceptionResolver = handlerExceptionResolver;
	}
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
									FilterChain filterChain) throws ServletException, IOException {
		
		//String requestPath = request.getRequestURI();
		
		// estrae l'header Authorization
		final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
		
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			// se l'header non è presente o non inizia con "Bearer ", passa al prossimo filtro
			filterChain.doFilter(request, response);
			return;
		}
		
		try {
			// estrae il token dal JWT
			final String token = authHeader.substring(7);  // toglie "Bearer " e restituisce il token puro
			// estrae lo username dal token
			final String username = jwtService.extractUsername(token);
			
			// verifica che il nome utente non sia null e non ci sia già un'autenticazione attiva
			if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
				
				UserDetails userDetails = userDetailsImplService.loadUserByUsername(username);
				
				// verifica la validità del token
				if (jwtService.isTokenValid(token, userDetails)) {
					// crea un oggetto Authentication e lo imposta nel contesto di sicurezza
					UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
										userDetails, null, userDetails.getAuthorities());
					
					auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    
                    SecurityContextHolder.getContext().setAuthentication(auth);
				}
				// prosegue la catena di filtri
				filterChain.doFilter(request, response);
			}
		} catch(Exception ex) {
			// gestisce le eccezioni passandole al gestore globale
			handlerExceptionResolver.resolveException(request, response, null, ex);
		}
	}

}
