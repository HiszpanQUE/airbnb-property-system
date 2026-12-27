package com.airbnb.dtos;

import com.airbnb.models.Role;
import com.airbnb.models.User;

public record UserResponseDto (
        Long id,
        String name,
        String lastname,
        String email,
        Role role
){
    public static UserResponseDto from(User user){
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getLastname(),
                user.getEmail(),
                user.getRole()
        );
    }
}
