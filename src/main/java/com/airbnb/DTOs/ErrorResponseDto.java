package com.airbnb.DTOs;

import java.time.LocalDateTime;

public record ErrorResponseDto(int status, String message, LocalDateTime timestamp) {}
