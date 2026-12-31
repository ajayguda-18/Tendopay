package com.samplebank.card.dto;

import java.time.Instant;

public record PinSetupResponse(
        String cardId,
        String status,
        Instant updatedAt
) {
}
