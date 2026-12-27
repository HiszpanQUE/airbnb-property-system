package com.airbnb.dtos;

import com.airbnb.models.Reservation;
import com.airbnb.models.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservationResponseDto(
        Long id,
        PropertyResponseDto property,
        PublicUserDto guest,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal totalPrice,
        ReservationStatus status
) {
    public static ReservationResponseDto from(Reservation r) {
        return new ReservationResponseDto(
            r.getId(),
            PropertyResponseDto.from(r.getProperty()),
            PublicUserDto.from(r.getGuest()),
            r.getStartDate(),
            r.getEndDate(),
            r.getTotalPrice(),
            r.getStatus()
        );
    }
}
