package com.miniproject.user_service.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miniproject.user_service.model.User;
import com.miniproject.user_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private User savedUser;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setUsername("john_doe");
        user.setEmail("john@example.com");
        user.setFullName("John Doe");
        user.setPhoneNumber("1234567890");
        user.setProfileImageUrl("/images/profile.jpg");

        savedUser = userRepository.save(user);
    }

    @Test
    void getUserProfile_ShouldReturnUserDetails() throws Exception {
        mockMvc.perform(get("/users/" + savedUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("john_doe"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    void patchUserProfile_ShouldUpdateFields() throws Exception {
        Map<String, Object> updates = Map.of(
                "email", "newemail@example.com",
                "fullName", "Johnathan Doe"
        );

        mockMvc.perform(patch("/users/" + savedUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updates)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("newemail@example.com"))
                .andExpect(jsonPath("$.fullName").value("Johnathan Doe"));
    }

    @Test
    void getUserProfile_NonExisting_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/users/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void patchUserProfile_InvalidJson_ShouldReturn400() throws Exception {
        String badJson = "{ \"email\": \"test@test.com\" "; // Missing closing brace

        mockMvc.perform(patch("/users/" + savedUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badJson))
                .andExpect(status().isBadRequest());
    }

}
