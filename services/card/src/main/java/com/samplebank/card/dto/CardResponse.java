package com.samplebank.card.dto;

public record CardResponse(
        String cardId,
        String applicationId,
        String maskedNumber,
        String cardType,
        Integer limitUsd,
        boolean pinSet
) {
}
