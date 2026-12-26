package com.airbnb.DTOs;

import com.airbnb.models.PropertyType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PropertyRequestDto(
        @NotBlank @Size(max = 255)
        String name,
        @NotBlank @Size(max = 2000)
        String description,
        @NotBlank @Size(max = 50)
        String city,
        @NotBlank @Size(max = 100)
        String address,
        @NotBlank @Size(max = 50)
        String country,
        @NotNull @Positive
        BigDecimal pricePerNight,
        @Min(1)
        int numberOfRooms,
        @Min(1)
        int maxGuests,
        @NotNull
        PropertyType type
) {
}
