package com.example.authorization_service;

import com.example.authorization_service.model.dtos.UserDTO;
import com.example.authorization_service.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Value;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthorizationServiceApplicationTests {
//
//    @Autowired
//    private JwtService jwtService;
//    @Autowired
//    private MockMvc mockMvc;
//    @Autowired
//    private ObjectMapper objectMapper;
//    @Value("${jwt.public-key}")
//    private String publicKeyPath;
//
//    @Test
//    void contextLoads() {
//    }
//
//    @Test
//    void testToken() {
//        // Arrange
//        UUID userId = UUID.randomUUID();
//        String username = "testuser";
//        String role = "USER";
//        UserDTO userDTO = new UserDTO(userId, username, role);
//
//        // Act
//        String token = jwtService.generateToken(userDTO);
//        var claims = jwtService.validateToken(token);
//
//        // Assert
//        assertEquals(userId.toString(), claims.getSubject());
//        assertEquals(username, claims.get("username", String.class));
//        assertEquals(role, claims.get("role", String.class));
//        assertNotNull(claims.getExpiration());
//    }
//
//    @Test
//    void integrationTest_loginAndValidateToken() throws Exception {
//         // Login user
//        String loginJson = "{" +
//                "\"username\": \"john_doe\"," +
//                "\"password\": \"StrongPass123!\"}";
//        MvcResult result = mockMvc.perform(
//                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/auth/login")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(loginJson)
//        ).andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
//         .andReturn();
//
//        // Extract token
//        String response = result.getResponse().getContentAsString();
//        String token = objectMapper.readTree(response).get("token").asText();
//
//        // Load public key
//        String key = Files.readString(Path.of(publicKeyPath))
//                .replaceAll("-----[A-Z ]+-----", "")
//                .replaceAll("\\s", "");
//        byte[] bytes = Base64.getDecoder().decode(key);
//        X509EncodedKeySpec spec = new X509EncodedKeySpec(bytes);
//        PublicKey publicKey = KeyFactory.getInstance("RSA").generatePublic(spec);
//
//        // Validate token
//        Claims claims = Jwts.parserBuilder()
//                .setSigningKey(publicKey)
//                .build()
//                .parseClaimsJws(token)
//                .getBody();
//        assertEquals("john_doe", claims.get("username", String.class));
//        assertEquals("USER", claims.get("role", String.class));
//        assertNotNull(claims.getExpiration());
//    }

}
