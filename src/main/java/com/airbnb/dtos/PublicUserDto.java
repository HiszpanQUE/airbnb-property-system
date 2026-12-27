package com.airbnb.dtos;

import com.airbnb.models.Role;
import com.airbnb.models.User;

public record PublicUserDto(Long id, String name, String lastname, Role role) {
    public static PublicUserDto from(User user) {
        return new PublicUserDto(user.getId(), user.getName(), user.getLastname(), user.getRole());
    }
}