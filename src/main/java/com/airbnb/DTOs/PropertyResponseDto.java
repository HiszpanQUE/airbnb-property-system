package com.airbnb.DTOs;

import com.airbnb.models.Property;
import com.airbnb.models.PropertyType;

import java.math.BigDecimal;

public record PropertyResponseDto(
        Long id,
        String name,
        String description,
        String city,
        String address,
        String country,
        BigDecimal pricePerNight,
        int numberOfRooms,
        int maxGuests,
        PropertyType type,
        PublicUserDto owner
) {
    public static PropertyResponseDto from(Property p) {
        return new PropertyResponseDto(
                p.getId(), p.getName(), p.getDescription(), p.getCity(),
                p.getAddress(), p.getCountry(), p.getPricePerNight(),
                p.getNumberOfRooms(), p.getMaxGuests(), p.getType(),
                PublicUserDto.from(p.getOwner())
        );
    }
}
