package com.example.rentvideo.controller;

import com.example.rentvideo.dto.UserRegistrationDTO;
import com.example.rentvideo.model.Role;
import com.example.rentvideo.model.Video;
import com.example.rentvideo.repository.UserRepository;
import com.example.rentvideo.repository.VideoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class VideoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        videoRepository.deleteAll();
        userRepository.deleteAll();

        // Create a CUSTOMER user
        UserRegistrationDTO customerDto = UserRegistrationDTO.builder()
                .email("customer@example.com")
                .password("password")
                .firstName("Cust")
                .lastName("Omer")
                .role(Role.CUSTOMER)
                .build();
        
        // Create an ADMIN user
        UserRegistrationDTO adminDto = UserRegistrationDTO.builder()
                .email("admin@example.com")
                .password("password")
                .firstName("Ad")
                .lastName("Min")
                .role(Role.ADMIN)
                .build();

        try {
            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(customerDto)))
                    .andExpect(status().isCreated());

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(adminDto)))
                    .andExpect(status().isCreated());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testGetAllVideos_Unauthenticated_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/videos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetAllVideos_AuthenticatedCustomer_ReturnsOk() throws Exception {
        Video video = new Video(null, "Inception", "Christopher Nolan", "Sci-Fi", true);
        videoRepository.save(video);

        mockMvc.perform(get("/api/videos")
                        .with(httpBasic("customer@example.com", "password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Inception")));
    }

    @Test
    void testCreateVideo_CustomerRole_ReturnsForbidden() throws Exception {
        Video video = new Video(null, "Interstellar", "Christopher Nolan", "Sci-Fi", true);

        mockMvc.perform(post("/api/videos")
                        .with(httpBasic("customer@example.com", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(video)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testCreateVideo_AdminRole_ReturnsCreated() throws Exception {
        Video video = new Video(null, "Interstellar", "Christopher Nolan", "Sci-Fi", true);

        mockMvc.perform(post("/api/videos")
                        .with(httpBasic("admin@example.com", "password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(video)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("Interstellar")));
    }

    @Test
    void testGetVideoById_NotFound_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/videos/999")
                        .with(httpBasic("customer@example.com", "password")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("Video not found with id: 999")));
    }
}
