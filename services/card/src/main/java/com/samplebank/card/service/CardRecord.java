package com.samplebank.card.service;

import java.time.Instant;

public class CardRecord {

    private final String cardId;
    private final String applicationId;
    private final String identityReference;
    private final String maskedNumber;
    private final String cardType;
    private final int limitUsd;
    private final Instant issuedAt;
    private String pin;
    private boolean pinSet;

    public CardRecord(
            String cardId,
            String applicationId,
            String identityReference,
            String maskedNumber,
            String cardType,
            int limitUsd,
            String temporaryPin,
            Instant issuedAt
    ) {
        this.cardId = cardId;
        this.applicationId = applicationId;
        this.identityReference = identityReference;
        this.maskedNumber = maskedNumber;
        this.cardType = cardType;
        this.limitUsd = limitUsd;
        this.pin = temporaryPin;
        this.pinSet = false;
        this.issuedAt = issuedAt;
    }

    public String getCardId() {
        return cardId;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public String getIdentityReference() {
        return identityReference;
    }

    public String getMaskedNumber() {
        return maskedNumber;
    }

    public String getCardType() {
        return cardType;
    }

    public int getLimitUsd() {
        return limitUsd;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public String getPin() {
        return pin;
    }

    public boolean isPinSet() {
        return pinSet;
    }

    public void setPermanentPin(String newPin) {
        this.pin = newPin;
        this.pinSet = true;
    }
}
