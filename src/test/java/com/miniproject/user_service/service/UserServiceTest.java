package com.miniproject.user_service.service;

import com.miniproject.user_service.DTO.UserDTO;
import com.miniproject.user_service.exceptions.UserNotFoundException;
import com.miniproject.user_service.model.User;
import com.miniproject.user_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User sampleUser;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);

        sampleUser = new User();
        sampleUser.setId(1L);
        sampleUser.setUsername("testuser");
        sampleUser.setEmail("test@example.com");
        sampleUser.setFullName("Test User");
        sampleUser.setPhoneNumber("1234567890");
        sampleUser.setProfileImageUrl("/images/test.jpg");
    }

    @Test
    void getUserProfile_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        UserDTO result = userService.getUserProfile(1L);

        assertNotNull(result);
        assertEquals(sampleUser.getId(), result.getId());
        assertEquals(sampleUser.getUsername(), result.getUsername());
        assertEquals(sampleUser.getEmail(), result.getEmail());
        assertEquals(sampleUser.getFullName(), result.getFullName());
        assertEquals(sampleUser.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(sampleUser.getProfileImageUrl(), result.getProfileImageUrl());
    }

    @Test
    void getUserProfile_UserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserProfile(1L));
    }

    @Test
    void patchUserProfile_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        Map<String, Object> updates = new HashMap<>();
        updates.put("username", "newusername");
        updates.put("email", "newemail@example.com");
        updates.put("fullName", "New Name");
        updates.put("phoneNumber", "0987654321");
        updates.put("profileImageUrl", "/images/new.jpg");

        UserDTO updatedUserDTO = userService.patchUserProfile(1L, updates);

        assertNotNull(updatedUserDTO);
        assertEquals("newusername", updatedUserDTO.getUsername());
        assertEquals("newemail@example.com", updatedUserDTO.getEmail());
        assertEquals("New Name", updatedUserDTO.getFullName());
        assertEquals("0987654321", updatedUserDTO.getPhoneNumber());
        assertEquals("/images/new.jpg", updatedUserDTO.getProfileImageUrl());
    }

    @Test
    void patchUserProfile_UserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        Map<String, Object> updates = Map.of("username", "newusername");

        assertThrows(UserNotFoundException.class, () -> userService.patchUserProfile(1L, updates));
    }
}
