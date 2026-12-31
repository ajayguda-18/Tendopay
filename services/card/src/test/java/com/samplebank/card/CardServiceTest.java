package com.samplebank.card;

import com.samplebank.card.dto.CardIssueRequest;
import com.samplebank.card.dto.CardIssueResponse;
import com.samplebank.card.dto.PinAuditEntry;
import com.samplebank.card.dto.PinSetupRequest;
import com.samplebank.card.dto.PinSetupResponse;
import com.samplebank.card.exception.CardServiceException;
import com.samplebank.card.service.CardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardServiceTest {

    private CardService cardService;

    @BeforeEach
    void setUp() {
        cardService = new CardService();
    }

    @Test
    void issuesExpectedTiersForScores() {
        CardIssueResponse platinum = cardService.issueCard(new CardIssueRequest("app-500", "APPROVED", 500, "id-500"));
        assertEquals("PLATINUM", platinum.cardType());
        assertEquals(40000, platinum.limitUsd());
        assertNotNull(platinum.cardId());
        assertNotNull(platinum.temporaryPin());
        assertFalse(platinum.pinSet());

        CardIssueResponse gold = cardService.issueCard(new CardIssueRequest("app-300", "APPROVED", 300, "id-300"));
        assertEquals("GOLD", gold.cardType());
        assertEquals(20000, gold.limitUsd());

        CardIssueResponse visa = cardService.issueCard(new CardIssueRequest("app-150", "APPROVED", 150, "id-150"));
        assertEquals("VISA", visa.cardType());
        assertEquals(10000, visa.limitUsd());

        CardIssueResponse docs = cardService.issueCard(new CardIssueRequest("app-50", "DOCUMENTS_REQUIRED", 50, "id-50"));
        assertEquals("DOCUMENTS_REQUIRED", docs.status());
        assertNull(docs.cardId());
        assertNull(docs.cardType());
        assertNull(docs.limitUsd());
        assertNull(docs.temporaryPin());
    }

    @Test
    void preventsDuplicateCardGeneration() {
        CardIssueResponse first = cardService.issueCard(new CardIssueRequest("app-dup", "APPROVED", 500, "id-dup"));
        CardIssueResponse second = cardService.issueCard(new CardIssueRequest("app-dup", "APPROVED", 500, "id-dup"));

        assertEquals(first.cardId(), second.cardId());
        assertNull(second.temporaryPin());
    }

    @Test
    void handlesFirstTimePinChangeAndRecordsAudit() {
        CardIssueResponse issued = cardService.issueCard(new CardIssueRequest("app-pin", "APPROVED", 300, "id-pin"));

        PinSetupResponse setup = cardService.setupPin(new PinSetupRequest(
                issued.cardId(),
                "id-pin",
                issued.temporaryPin(),
                "9876",
                "9876"
        ));

        assertEquals("PIN_SET", setup.status());
        assertTrue(cardService.getCard(issued.cardId()).pinSet());

        List<PinAuditEntry> audit = cardService.getAuditEntries(issued.cardId());
        assertEquals(1, audit.size());
        assertEquals("PIN_SET", audit.getFirst().action());

        CardServiceException duplicate = assertThrows(CardServiceException.class, () ->
                cardService.setupPin(new PinSetupRequest(
                        issued.cardId(),
                        "id-pin",
                        issued.temporaryPin(),
                        "4321",
                        "4321"
                )));
        assertEquals(HttpStatus.CONFLICT, duplicate.getStatus());
    }
}
