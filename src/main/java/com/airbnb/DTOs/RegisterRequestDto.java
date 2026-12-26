package com.airbnb.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto (
        @NotBlank(message = "Name is required") @Size(max = 50)
        String name,
        @NotBlank(message = "Lastname is required") @Size(max = 50)
        String lastname,
        @NotBlank(message = "Email is required") @Email(message = "Invalid email format") @Size(max = 50)
        String email,
        @NotBlank @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        String password,
        String role
){
}
