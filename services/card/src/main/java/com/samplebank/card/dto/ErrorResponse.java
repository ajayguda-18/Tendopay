package com.samplebank.card.dto;

public record ErrorResponse(
        String code,
        String message
) {
}
