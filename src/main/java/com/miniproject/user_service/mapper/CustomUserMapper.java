package com.miniproject.user_service.mapper;

import com.miniproject.user_service.DTO.UserDTO;
import com.miniproject.user_service.model.User;
import org.springframework.stereotype.Component;

@Component
public class CustomUserMapper {

    public UserDTO toDTO(User user) {
        if (user == null) return null;

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setProfileImageUrl(user.getProfileImageUrl());
        return dto;
    }

}