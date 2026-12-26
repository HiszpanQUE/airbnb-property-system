package com.airbnb.DTOs;

import com.airbnb.models.Review;

import java.time.LocalDateTime;

public record ReviewResponseDto(
        Long id,
        int rating,
        String comment,
        LocalDateTime createdAt,
        PublicUserDto author
) {
    public static ReviewResponseDto from(Review r) {
        return new ReviewResponseDto(
                r.getId(), r.getRating(), r.getComment(),
                r.getCreatedAt(), PublicUserDto.from(r.getAuthor())
        );
    }
}
