package com.samplebank.card.dto;

public record CardIssueResponse(
        String cardId,
        String applicationId,
        String maskedNumber,
        String cardType,
        Integer limitUsd,
        String status,
        boolean pinSet,
        String temporaryPin
) {
}
