package com.airbnb.controllers;

import com.airbnb.dtos.ReservationResponseDto;
import com.airbnb.models.Reservation;
import com.airbnb.models.User;
import com.airbnb.services.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationService reservationService;

    @GetMapping("/myReservations")
    public ResponseEntity<List<ReservationResponseDto>> getMyReservations(@AuthenticationPrincipal User currentUser) {
        List<ReservationResponseDto> reservations = reservationService.findByGuestId(currentUser.getId())
                .stream()
                .map(ReservationResponseDto::from)
                .toList();
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/hostReservations")
    @PreAuthorize("hasRole('HOST')")
    public ResponseEntity<List<ReservationResponseDto>> getHostReservations(@AuthenticationPrincipal User currentUser) {
        List<ReservationResponseDto> reservations = reservationService.findByPropertyOwnerId(currentUser.getId())
                .stream()
                .map(ReservationResponseDto::from)
                .toList();
        return ResponseEntity.ok(reservations);
    }

    @PreAuthorize("hasRole('HOST')")
    @PatchMapping("/{reservationId}/confirm")
    public ResponseEntity<ReservationResponseDto> confirmReservation(@PathVariable long reservationId, @AuthenticationPrincipal User currentUser) {
        Reservation reservation = reservationService.confirmReservation(reservationId, currentUser.getId());
        return ResponseEntity.ok(ReservationResponseDto.from(reservation));
    }

    @PatchMapping("/{reservationId}/cancel")
    public ResponseEntity<ReservationResponseDto> cancelReservation(@PathVariable long reservationId, @AuthenticationPrincipal User currentUser) {
        Reservation reservation = reservationService.cancelReservation(reservationId, currentUser.getId());
        return ResponseEntity.ok(ReservationResponseDto.from(reservation));
    }
}
