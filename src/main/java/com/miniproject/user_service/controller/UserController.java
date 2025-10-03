package com.miniproject.user_service.controller;

import com.miniproject.user_service.DTO.UserDTO;
import com.miniproject.user_service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Service", description = "Operations for managing users")
public class UserController {

    private final UserService userService;

    // Get user profile by ID
    @GetMapping("/{userId}")@Operation(
            summary = "Get User Profile",
            description = "Fetches the profile information of the user identified by the given user ID."
    )
    public ResponseEntity<UserDTO> getUserProfile(@PathVariable Long userId) {
        UserDTO userDTO = userService.getUserProfile(userId);
        return ResponseEntity.ok(userDTO);
    }

    @PatchMapping("/{userId}")
    @Operation(
            summary = "Update User Profile",
            description = "Updates the user profile information for the given user ID. Accepts full or partial user details."
    )
    public ResponseEntity<UserDTO> patchUserProfile(
            @PathVariable Long userId,
            @RequestBody Map<String, Object> updates) {
        UserDTO updatedUser = userService.patchUserProfile(userId, updates);
        return ResponseEntity.ok(updatedUser);
    }
}
