package com.airbnb.dtos;

import java.time.LocalDateTime;

public record ErrorResponseDto(int status, String message, LocalDateTime timestamp) {}
