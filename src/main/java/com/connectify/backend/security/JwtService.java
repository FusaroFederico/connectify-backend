package com.connectify.backend.security;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
	
	@Value("${security.jwt.secret-key}")
	private String jwtSecretKey;
	
	private final long expiration_time = 86400000; // 1 giorno in ms
	
	// Ottiene la chiave di firma dalla decodifica della secret key
	private Key getSigningKey() {
		byte[] keyBites = Decoders.BASE64.decode(jwtSecretKey);
		return Keys.hmacShaKeyFor(keyBites);
	}
	
	// genera il token 
	public String generateToken(UserDetails userDetails) {
		return Jwts.builder()
				.setSubject(userDetails.getUsername())
				.setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + expiration_time))
				.signWith(getSigningKey(), SignatureAlgorithm.HS256)
				.compact();
	}
	
	// estrae i claims(informazioni) dal token
	public Claims extractClaims(String token) {
		Claims claims = Jwts.parserBuilder()
				.setSigningKey(getSigningKey())  // imposta la chiave segreta per la verifica della firma del token
				.build()
				.parseClaimsJws(token)  // decodifica e verifica il token
				.getBody();  // ottiene il corpo del JWT, ovvero i claims
		return claims;
	}
	
	// estrae lo username dai Claims
	public String extractUsername(String token) {
		return extractClaims(token).getSubject();
	}
	
	// verifica la validità del token
	public boolean isTokenValid(String token, UserDetails userDetails) {
		final String username = extractUsername(token);
		boolean isTokenExpired = extractClaims(token).getExpiration().before(new Date());
		
		return (username.equals(userDetails.getUsername()) && !isTokenExpired);
	}
	
}
