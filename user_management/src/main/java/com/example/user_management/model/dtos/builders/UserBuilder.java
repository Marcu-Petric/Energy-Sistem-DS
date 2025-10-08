package com.example.user_management.model.dtos.builders;

import com.example.user_management.model.UserEntity;
import com.example.user_management.model.dtos.UserDTO;
import com.example.user_management.model.dtos.UserInfoDTO;

public class UserBuilder {
    public static UserDTO toUserDTO(UserEntity user) {
        return new UserDTO(
                user.getId(),
                user.getUsername()
        );
    }

    public static UserEntity toUserEntity(UserInfoDTO userInfoDTO) {
        var entity = new UserEntity();
        entity.setUsername(userInfoDTO.getUsername());
        return entity;
    }
}
