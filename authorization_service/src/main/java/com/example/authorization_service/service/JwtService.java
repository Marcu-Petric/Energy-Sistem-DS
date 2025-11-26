package com.example.authorization_service.service;

import com.example.authorization_service.model.dtos.UserDTO;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;

@Service
public class JwtService {
    private SecretKey secretKey;

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expirationMs;

    public JwtService() {
    }

    private SecretKey getSecretKey() {
        if (secretKey == null) {
            secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        }
        return secretKey;
    }

    public String generateToken(UserDTO userDTO) {
        return Jwts.builder()
                .setSubject(userDTO.id().toString())
                .claim("username", userDTO.username())
                .claim("role", userDTO.role())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims validateToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public UserDTO getUserFromToken(String token) {
        Claims claims = validateToken(token);
        return new UserDTO(
                UUID.fromString(claims.getSubject()),
                claims.get("username", String.class),
                claims.get("role", String.class),
                null // Name is not stored in token
        );
    }
}
