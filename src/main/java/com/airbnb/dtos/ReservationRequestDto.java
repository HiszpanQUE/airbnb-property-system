package com.airbnb.dtos;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ReservationRequestDto(
        @NotNull @FutureOrPresent
        LocalDate startDate,
        @NotNull @Future
        LocalDate endDate
) {
}
