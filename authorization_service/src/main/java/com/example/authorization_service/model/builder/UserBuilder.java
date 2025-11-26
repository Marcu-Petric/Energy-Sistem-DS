package com.example.authorization_service.model.builder;

import com.example.authorization_service.model.Role;
import com.example.authorization_service.model.UserEntity;
import com.example.authorization_service.model.dtos.UserDTO;

public class UserBuilder {

    public static UserDTO toDTO(UserEntity userEntity) {
        return new UserDTO(
                userEntity.getId(),
                userEntity.getUsername(),
                userEntity.getRole().name(),
                userEntity.getName()
        );
    }

    public static UserEntity toEntity(String username, String hashedPassword, Role role) {
        var userEntity = new UserEntity();
        userEntity.setUsername(username);
        userEntity.setPassword(hashedPassword);
        userEntity.setRole(role);
        return userEntity;
    }
}
