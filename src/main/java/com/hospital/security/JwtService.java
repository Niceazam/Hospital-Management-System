package com.hospital.security;

import org.springframework.beans.factory.annotation.Value;
import java.security.Key;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	@Value("${jwt.secret}")
	private String secretKey;

	public String generateToken(UserDetails userDetails) {

		String role = userDetails.getAuthorities().iterator().next().getAuthority();

		String name = userDetails instanceof CustomUserDetails ? ((CustomUserDetails) userDetails).getName()
				: userDetails.getUsername();

		return Jwts.builder().subject(userDetails.getUsername()).claim("role", role).claim("name", name)
				.issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))
				.signWith(getSignInKey()).compact();
	}

	public String extractUsername(String token) {
		return extractAllClaims(token).getSubject();
	}

	public boolean isTokenValid(String token, UserDetails userDetails) {

		String username = extractUsername(token);

		return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
	}

	private boolean isTokenExpired(String token) {
		return extractAllClaims(token).getExpiration().before(new Date());
	}

	private Claims extractAllClaims(String token) {

		return Jwts.parser().verifyWith((SecretKey) getSignInKey()).build().parseSignedClaims(token).getPayload();
	}

	private Key getSignInKey() {

		byte[] keyBytes = Decoders.BASE64.decode(secretKey);

		return Keys.hmacShaKeyFor(keyBytes);
	}
}