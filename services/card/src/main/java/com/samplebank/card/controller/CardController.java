package com.samplebank.card.controller;

import com.samplebank.card.dto.CardIssueRequest;
import com.samplebank.card.dto.CardIssueResponse;
import com.samplebank.card.dto.CardResponse;
import com.samplebank.card.dto.PinAuditEntry;
import com.samplebank.card.dto.PinSetupRequest;
import com.samplebank.card.dto.PinSetupResponse;
import com.samplebank.card.service.CardService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping("/internal/cards/issue")
    public ResponseEntity<CardIssueResponse> issueCard(@Valid @RequestBody CardIssueRequest request) {
        return ResponseEntity.ok(cardService.issueCard(request));
    }

    @GetMapping("/api/cards/{cardId}")
    public ResponseEntity<CardResponse> getCard(@PathVariable String cardId) {
        return ResponseEntity.ok(cardService.getCard(cardId));
    }

    @PostMapping("/api/pin/setup")
    public ResponseEntity<PinSetupResponse> setupPin(@Valid @RequestBody PinSetupRequest request) {
        return ResponseEntity.ok(cardService.setupPin(request));
    }

    @GetMapping("/internal/cards/{cardId}/audit")
    public ResponseEntity<List<PinAuditEntry>> getAuditEntries(@PathVariable String cardId) {
        return ResponseEntity.ok(cardService.getAuditEntries(cardId));
    }
}
