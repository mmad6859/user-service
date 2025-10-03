package com.miniproject.user_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miniproject.user_service.DTO.UserDTO;
import com.miniproject.user_service.exceptions.UserNotFoundException;
import com.miniproject.user_service.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserDTO sampleUserDTO;

    @BeforeEach
    public void setup() {
        sampleUserDTO = new UserDTO();
        sampleUserDTO.setId(1L);
        sampleUserDTO.setUsername("testuser");
        sampleUserDTO.setEmail("test@example.com");
        sampleUserDTO.setFullName("Test User");
        sampleUserDTO.setPhoneNumber("1234567890");
        sampleUserDTO.setProfileImageUrl("/images/test.jpg");
    }

    @Test
    public void getUserProfile_ReturnsUser() throws Exception {
        Mockito.when(userService.getUserProfile(1L)).thenReturn(sampleUserDTO);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(sampleUserDTO.getId()))
                .andExpect(jsonPath("$.username").value(sampleUserDTO.getUsername()))
                .andExpect(jsonPath("$.email").value(sampleUserDTO.getEmail()))
                .andExpect(jsonPath("$.fullName").value(sampleUserDTO.getFullName()))
                .andExpect(jsonPath("$.phoneNumber").value(sampleUserDTO.getPhoneNumber()))
                .andExpect(jsonPath("$.profileImageUrl").value(sampleUserDTO.getProfileImageUrl()));
    }

    @Test
    public void patchUserProfile_ReturnsUpdatedUser() throws Exception {
        Map<String, Object> updates = Map.of(
                "username", "updatedUser",
                "email", "updated@example.com"
        );

        UserDTO updatedUserDTO = new UserDTO();
        updatedUserDTO.setId(1L);
        updatedUserDTO.setUsername("updatedUser");
        updatedUserDTO.setEmail("updated@example.com");
        updatedUserDTO.setFullName(sampleUserDTO.getFullName());
        updatedUserDTO.setPhoneNumber(sampleUserDTO.getPhoneNumber());
        updatedUserDTO.setProfileImageUrl(sampleUserDTO.getProfileImageUrl());

        Mockito.when(userService.patchUserProfile(eq(1L), any(Map.class))).thenReturn(updatedUserDTO);

        mockMvc.perform(patch("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updates)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("updatedUser"))
                .andExpect(jsonPath("$.email").value("updated@example.com"));
    }

    @Test
    public void getUserProfile_WhenUserNotFound_ShouldReturn404() throws Exception {
        Mockito.when(userService.getUserProfile(99L))
                .thenThrow(new UserNotFoundException("User not found with id 99"));

        mockMvc.perform(get("/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("User not found with id 99"));
    }

    @Test
    public void patchUserProfile_WhenUserNotFound_ShouldReturn404() throws Exception {
        Map<String, Object> updates = Map.of("email", "new@mail.com");

        Mockito.when(userService.patchUserProfile(eq(99L), any()))
                .thenThrow(new UserNotFoundException("User not found with id 99"));

        mockMvc.perform(patch("/users/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updates)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("User not found with id 99"));
    }

    @Test
    public void patchUserProfile_WithInvalidJson_ShouldReturn400() throws Exception {
        String invalidJson = "{ \"username\": \"testuser\", "; // malformed JSON (missing closing brace)

        mockMvc.perform(patch("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }


}