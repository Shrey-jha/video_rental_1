package com.example.rentvideo.controller;

import com.example.rentvideo.dto.UserRegistrationDTO;
import com.example.rentvideo.model.Role;
import com.example.rentvideo.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void testRegisterUser_Success() throws Exception {
        UserRegistrationDTO dto = UserRegistrationDTO.builder()
                .email("test@example.com")
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .role(Role.CUSTOMER)
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.email", is("test@example.com")));
    }

    @Test
    void testRegisterUser_DuplicateEmail_ThrowsConflict() throws Exception {
        UserRegistrationDTO dto = UserRegistrationDTO.builder()
                .email("duplicate@example.com")
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .role(Role.CUSTOMER)
                .build();

        // Register once
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        // Register twice
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", is("EMail: duplicate@example.com is already present")))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void testLogin_Success() throws Exception {
        // Register user first
        UserRegistrationDTO dto = UserRegistrationDTO.builder()
                .email("login@example.com")
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .role(Role.CUSTOMER)
                .build();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        // Attempt login via Basic Auth
        mockMvc.perform(get("/api/auth/login")
                        .with(httpBasic("login@example.com", "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", is("Welcome, login@example.com! Authentication successful.")));
    }

    @Test
    void testLogin_InvalidCredentials_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/auth/login")
                        .with(httpBasic("nonexistent@example.com", "wrongpassword")))
                .andExpect(status().isUnauthorized());
    }
}
