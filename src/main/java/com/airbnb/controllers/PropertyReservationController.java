package com.airbnb.controllers;

import com.airbnb.dtos.ReservationRequestDto;
import com.airbnb.dtos.ReservationResponseDto;
import com.airbnb.models.Reservation;
import com.airbnb.models.User;
import com.airbnb.services.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/properties")
@RequiredArgsConstructor
public class PropertyReservationController {
    private final ReservationService reservationService;

    @PostMapping("/{propertyId}/reservations")
    public ResponseEntity<ReservationResponseDto> createReservation(
            @PathVariable Long propertyId,
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody ReservationRequestDto reservationRequest
            ){
        Reservation newReservation = reservationService.createReservation(
                propertyId,
                currentUser.getId(),
                reservationRequest.startDate(),
                reservationRequest.endDate()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(ReservationResponseDto.from(newReservation));
    }
}
