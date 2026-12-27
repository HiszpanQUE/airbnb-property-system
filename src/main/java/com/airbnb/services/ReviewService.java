package com.airbnb.services;

import com.airbnb.dtos.ReviewRequestDto;
import com.airbnb.exceptions.BadRequestException;
import com.airbnb.exceptions.ConflictException;
import com.airbnb.exceptions.ForbiddenException;
import com.airbnb.exceptions.NotFoundException;
import com.airbnb.models.Reservation;
import com.airbnb.models.ReservationStatus;
import com.airbnb.models.Review;
import com.airbnb.models.User;
import com.airbnb.repositories.ReservationRepository;
import com.airbnb.repositories.ReviewRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;

    public List<Review> getReviewsForProperty(Long propertyId) {
        return reviewRepository.findByPropertyIdOrderByCreatedAtDesc(propertyId);
    }

    @Transactional
    public Review createReview(Long reservationId, ReviewRequestDto dto, User currentUser) {
        if (dto.rating() < 1 || dto.rating() > 5) {
            throw new BadRequestException("Rating must be between 1 and 5");
        }

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation not found"));

        if (!Objects.equals(reservation.getGuest().getId(), currentUser.getId())) {
            throw new ForbiddenException("Only the guest who made this reservation can leave a review");
        }

        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BadRequestException("Only confirmed reservations can be reviewed");
        }

        if (!reservation.getEndDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("You can leave a review only after the stay has ended");
        }

        if (reviewRepository.existsByReservationId(reservationId)) {
            throw new ConflictException("Review for this reservation already exists");
        }

        Review review = new Review();
        review.setRating(dto.rating());
        review.setComment(dto.comment());
        review.setProperty(reservation.getProperty());
        review.setAuthor(currentUser);
        review.setReservation(reservation);

        return reviewRepository.save(review);
    }
}
