package com.samplebank.card.dto;

import java.time.Instant;

public record PinAuditEntry(
        String auditId,
        String cardId,
        String applicationId,
        String action,
        Instant changedAt
) {
}
