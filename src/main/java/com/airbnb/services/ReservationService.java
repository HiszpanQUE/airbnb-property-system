package com.airbnb.services;

import com.airbnb.exceptions.BadRequestException;
import com.airbnb.exceptions.ConflictException;
import com.airbnb.exceptions.ForbiddenException;
import com.airbnb.exceptions.NotFoundException;
import com.airbnb.models.Property;
import com.airbnb.models.Reservation;
import com.airbnb.models.ReservationStatus;
import com.airbnb.models.User;
import com.airbnb.repositories.PropertyRepository;
import com.airbnb.repositories.ReservationRepository;
import com.airbnb.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    public List<Reservation> findByGuestId(Long guestId) {
        return reservationRepository.findByGuestId(guestId);
    }

    public List<Reservation> findByPropertyOwnerId(Long propertyOwnerId) {
        return reservationRepository.findByPropertyOwnerId(propertyOwnerId);
    }

    @Transactional
    public Reservation createReservation(Long propertyId, Long guestId, LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate) || endDate.isEqual(startDate)) {
            throw new BadRequestException("End date must be after start date");
        }

        Property property = propertyRepository.findByIdForUpdate(propertyId).orElseThrow(() -> new NotFoundException("Property Not Found"));

        User guest = userRepository.findById(guestId).orElseThrow(() -> new NotFoundException("Guest Not Found"));

        boolean isOccupied = reservationRepository.existsByPropertyIdAndStatusNotAndStartDateLessThanAndEndDateGreaterThan(
                propertyId,
                ReservationStatus.CANCELLED,
                endDate,
                startDate
        );

        if (isOccupied) {
            throw new ConflictException("Property is already occupied in this date");
        }

        long nights = ChronoUnit.DAYS.between(startDate, endDate);
        BigDecimal totalPrice = property.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        Reservation reservation = new Reservation();
        reservation.setProperty(property);
        reservation.setGuest(guest);
        reservation.setStartDate(startDate);
        reservation.setEndDate(endDate);
        reservation.setTotalPrice(totalPrice);
        reservation.setStatus(ReservationStatus.PENDING);

        return  reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation confirmReservation(Long reservationId, Long ownerId) {
        Reservation reservation = reservationRepository.findById(reservationId).orElseThrow(() -> new NotFoundException("Reservation not found"));

        if(!Objects.equals(reservation.getProperty().getOwner().getId(), ownerId)) {
            throw new ForbiddenException("Only owner can confirm reservation");
        }

        if(reservation.getStatus().equals(ReservationStatus.CANCELLED)) {
            throw new BadRequestException("Reservation cancelled, cannot confirm reservation");
        }

        if (reservation.getStatus().equals(ReservationStatus.CONFIRMED)) {
            throw new ConflictException("Reservation already confirmed");
        }

        if (reservation.getEndDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("A past reservation cannot be confirmed");
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation cancelReservation(Long reservationId, Long userId) {
        Reservation reservation = reservationRepository.findById(reservationId).orElseThrow(() -> new NotFoundException("Reservation not found"));

        boolean isGuest = Objects.equals(reservation.getGuest().getId(), userId);
        boolean isOwner = Objects.equals(reservation.getProperty().getOwner().getId(), userId);

        if (!isGuest && !isOwner) {
            throw new ForbiddenException("Only guest or property owner can cancel this reservation");
        }

        if (reservation.getStatus().equals(ReservationStatus.CANCELLED)) {
            throw new ConflictException("Reservation already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }
}
