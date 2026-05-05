package com.example.order.service;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;

@Component
public class JwtUtil {

	   private final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

	    public String generateToken(String username) {
	        return Jwts.builder()
	                .setSubject(username)
	                .signWith(key)
	                .compact();
	    }

}
