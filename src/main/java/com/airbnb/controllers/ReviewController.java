package com.airbnb.controllers;

import com.airbnb.DTOs.ReviewRequestDto;
import com.airbnb.DTOs.ReviewResponseDto;
import com.airbnb.models.Review;
import com.airbnb.models.User;
import com.airbnb.services.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @PostMapping("/reservations/{reservationId}/review")
    public ResponseEntity<ReviewResponseDto> addReview(
            @PathVariable Long reservationId,
            @Valid @RequestBody ReviewRequestDto dto,
            @AuthenticationPrincipal User currentUser) {
        Review createdReview = reviewService.createReview(reservationId, dto, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(ReviewResponseDto.from(createdReview));
    }

    @GetMapping("/properties/{propertyId}/reviews")
    public ResponseEntity<List<ReviewResponseDto>> getReviews(@PathVariable Long propertyId) {
        List<ReviewResponseDto> reviews = reviewService.getReviewsForProperty(propertyId)
                .stream()
                .map(ReviewResponseDto::from)
                .toList();
        return ResponseEntity.ok(reviews);
    }
}
