package com.samplebank.application;

import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpClientErrorException;

@Component
class ServiceClients {
    public record Decision(int score, String status, String cardType, Integer limitUsd, boolean reusedScore) {}
    public record Issued(String cardId, String cardNumber, String firstTimePin) {}
    public record Masked(String cardId, String maskedNumber, boolean pinSetupComplete) {}

    private final RestClient ratings;
    private final RestClient cards;

    ServiceClients(@Value("${services.ratings}") String ratingUrl, @Value("${services.cards}") String cardUrl) {
        ratings = client(ratingUrl);
        cards = client(cardUrl);
    }
    static RestClient client(String base) {
        var http = new SimpleClientHttpRequestFactory();
        http.setConnectTimeout(Duration.ofSeconds(3));
        http.setReadTimeout(Duration.ofSeconds(8));
        return RestClient.builder().baseUrl(base).requestFactory(http).build();
    }
    Decision rate(ApplicationForm form) {
        return ratings.post().uri("/internal/ratings")
                .body(Map.of("customerKey",form.customerKey(), "annualSalaryUsd",form.annualSalaryUsd(),
                             "existingCardCount",form.existingCardCount()))
                .retrieve().body(Decision.class);
    }
    Issued issue(String id, ApplicationForm form, Decision d) {
        return cards.post().uri("/internal/cards")
                .body(Map.of("applicationId",id, "documentNumber",form.documentNumber(),
                      "status",d.status(), "cardType",d.cardType(), "limitUsd",d.limitUsd()))
                .retrieve().body(Issued.class);
    }
    Masked view(String id) {
        return cards.get().uri("/internal/cards/{id}",id).retrieve().body(Masked.class);
    }
    void changePin(String id, ApplicationController.PinForm form) {
        try {
            cards.post().uri("/internal/cards/{id}/pin", id).body(form).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException ex) {
            throw switch (ex.getStatusCode().value()) {
                case 409 -> new Failure(409,"PIN_ALREADY_SET","First-time setup is complete.");
                case 429 -> new Failure(429,"LOCKED","Too many attempts. Start a new demo application.");
                default -> new Failure(400,"INVALID_PIN_SETUP","Check the card, document, first-time PIN and confirmation.");
            };
        }
    }
}
