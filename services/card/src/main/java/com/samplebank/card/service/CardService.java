package com.samplebank.card.service;

import com.samplebank.card.dto.CardIssueRequest;
import com.samplebank.card.dto.CardIssueResponse;
import com.samplebank.card.dto.CardResponse;
import com.samplebank.card.dto.PinAuditEntry;
import com.samplebank.card.dto.PinSetupRequest;
import com.samplebank.card.dto.PinSetupResponse;
import com.samplebank.card.exception.CardServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class CardService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final Map<String, CardRecord> cardsById = new ConcurrentHashMap<>();
    private final Map<String, String> cardIdByApplicationId = new ConcurrentHashMap<>();
    private final List<PinAuditEntry> pinAuditTable = new CopyOnWriteArrayList<>();

    public synchronized CardIssueResponse issueCard(CardIssueRequest request) {
        String existingCardId = cardIdByApplicationId.get(request.applicationId());
        if (existingCardId != null) {
            CardRecord existing = cardsById.get(existingCardId);
            return new CardIssueResponse(
                    existing.getCardId(),
                    existing.getApplicationId(),
                    existing.getMaskedNumber(),
                    existing.getCardType(),
                    existing.getLimitUsd(),
                    "APPROVED",
                    existing.isPinSet(),
                    null
            );
        }

        if ("DOCUMENTS_REQUIRED".equalsIgnoreCase(request.status()) || request.score() == 50) {
            return new CardIssueResponse(
                    null,
                    request.applicationId(),
                    null,
                    null,
                    null,
                    "DOCUMENTS_REQUIRED",
                    false,
                    null
            );
        }

        if (!"APPROVED".equalsIgnoreCase(request.status())) {
            throw new CardServiceException(
                    "INVALID_DECISION_STATUS",
                    "Cards can only be issued for APPROVED decisions.",
                    HttpStatus.BAD_REQUEST
            );
        }

        CardTier tier = resolveTier(request.score());
        String cardId = "card-" + UUID.randomUUID().toString().substring(0, 8);
        String lastFour = String.format("%04d", RANDOM.nextInt(10000));
        String maskedNumber = "XXXX-XXXX-XXXX-" + lastFour;
        String temporaryPin = String.format("%04d", RANDOM.nextInt(10000));
        String identityRef = (request.identityReference() == null || request.identityReference().isBlank())
                ? request.applicationId()
                : request.identityReference();

        CardRecord record = new CardRecord(
                cardId,
                request.applicationId(),
                identityRef,
                maskedNumber,
                tier.cardType(),
                tier.limitUsd(),
                temporaryPin,
                Instant.now()
        );

        cardsById.put(cardId, record);
        cardIdByApplicationId.put(request.applicationId(), cardId);

        return new CardIssueResponse(
                record.getCardId(),
                record.getApplicationId(),
                record.getMaskedNumber(),
                record.getCardType(),
                record.getLimitUsd(),
                "APPROVED",
                record.isPinSet(),
                temporaryPin
        );
    }

    public CardResponse getCard(String cardId) {
        CardRecord record = cardsById.get(cardId);
        if (record == null) {
            throw new CardServiceException(
                    "CARD_NOT_FOUND",
                    "Card not found.",
                    HttpStatus.NOT_FOUND
            );
        }
        return toCardResponse(record);
    }

    public synchronized PinSetupResponse setupPin(PinSetupRequest request) {
        CardRecord record = cardsById.get(request.cardId());
        if (record == null) {
            throw new CardServiceException(
                    "CARD_NOT_FOUND",
                    "Card not found.",
                    HttpStatus.NOT_FOUND
            );
        }

        if (record.isPinSet()) {
            throw new CardServiceException(
                    "PIN_ALREADY_SET",
                    "PIN setup has already been completed for this card.",
                    HttpStatus.CONFLICT
            );
        }

        if (!record.getIdentityReference().equals(request.identityReference())) {
            throw new CardServiceException(
                    "IDENTITY_MISMATCH",
                    "Identity verification failed for this card.",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (!record.getPin().equals(request.temporaryPin())) {
            throw new CardServiceException(
                    "INVALID_TEMPORARY_PIN",
                    "Temporary PIN is invalid.",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (!request.newPin().equals(request.confirmPin())) {
            throw new CardServiceException(
                    "PIN_CONFIRMATION_MISMATCH",
                    "New PIN and confirmation PIN do not match.",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (request.newPin().equals(request.temporaryPin())) {
            throw new CardServiceException(
                    "PIN_REUSE_NOT_ALLOWED",
                    "New PIN must be different from the temporary PIN.",
                    HttpStatus.BAD_REQUEST
            );
        }

        Instant now = Instant.now();
        record.setPermanentPin(request.newPin());

        pinAuditTable.add(new PinAuditEntry(
                "audit-" + UUID.randomUUID().toString().substring(0, 8),
                record.getCardId(),
                record.getApplicationId(),
                "PIN_SET",
                now
        ));

        return new PinSetupResponse(record.getCardId(), "PIN_SET", now);
    }

    public List<PinAuditEntry> getAuditEntries(String cardId) {
        if (!cardsById.containsKey(cardId)) {
            throw new CardServiceException(
                    "CARD_NOT_FOUND",
                    "Card not found.",
                    HttpStatus.NOT_FOUND
            );
        }
        return pinAuditTable.stream()
                .filter(entry -> entry.cardId().equals(cardId))
                .toList();
    }

    private CardTier resolveTier(int score) {
        return switch (score) {
            case 500 -> new CardTier("PLATINUM", 40000);
            case 300 -> new CardTier("GOLD", 20000);
            case 150 -> new CardTier("VISA", 10000);
            default -> throw new CardServiceException(
                    "UNSUPPORTED_SCORE",
                    "Score is not eligible for card generation.",
                    HttpStatus.BAD_REQUEST
            );
        };
    }

    private CardResponse toCardResponse(CardRecord record) {
        return new CardResponse(
                record.getCardId(),
                record.getApplicationId(),
                record.getMaskedNumber(),
                record.getCardType(),
                record.getLimitUsd(),
                record.isPinSet()
        );
    }

    private record CardTier(String cardType, int limitUsd) {
    }
}
