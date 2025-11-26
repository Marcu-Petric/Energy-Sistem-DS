package com.example.user_management.model.dtos.builders;

import com.example.user_management.model.UserEntity;
import com.example.user_management.model.dtos.UserDTO;

public class UserBuilder {
    public static UserDTO toUserDTO(UserEntity user) {
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getBirthdate()
        );
    }

    public static UserEntity toUserEntity(UserDTO userDTO) {
        return new UserEntity(
                userDTO.getId(),
                userDTO.getUsername(),
                userDTO.getName(),
                userDTO.getBirthdate()
        );
    }
}
