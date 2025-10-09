package com.example.authorization_service.model.builder;

import com.example.authorization_service.model.UserEntity;
import com.example.authorization_service.model.dtos.UserDTO;

public class UserBuilder {

    public static UserDTO toDTO(UserEntity userEntity) {
        return new UserDTO(
                userEntity.getId(),
                userEntity.getUsername(),
                userEntity.getRole().name()
        );
    }
}
