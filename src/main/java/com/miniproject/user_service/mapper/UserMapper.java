package com.miniproject.user_service.mapper;
import com.miniproject.user_service.DTO.UserDTO;
import com.miniproject.user_service.model.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDTO toDTO(User user);

    User toUser(UserDTO userDTO);

}
