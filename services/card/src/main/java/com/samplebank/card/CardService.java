package com.samplebank.card;

import java.util.UUID;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class CardService {
    private final JdbcTemplate db;
    public CardService(JdbcTemplate db) { this.db = db; }

    public record Issue(@NotNull UUID applicationId, @NotNull String status, String cardType, Integer limitUsd,
                        @NotNull @Pattern(regexp="DEMO-[A-Z0-9-]{2,32}") String documentNumber) {}
    public record Issued(String cardId, String cardNumber, String firstTimePin) {}
    public record View(String cardId, String maskedNumber, boolean pinSetupComplete) {}

    public synchronized Issued issue(Issue request) {
        if (!"APPROVED".equals(request.status()) || request.cardType() == null || request.limitUsd() == null)
            throw new Failure(422, "NOT_APPROVED", "Only approved applications can receive a card.");
        int expected = switch (request.cardType()) {
            case "PLATINUM" -> 40000;
            case "GOLD" -> 20000;
            case "VISA" -> 10000;
            default -> throw new IllegalArgumentException();
        };
        if (expected != request.limitUsd()) throw new IllegalArgumentException();

        String applicationId = request.applicationId().toString();
        var prior = db.queryForList("select card_id from demo_cards where application_id=?", String.class, applicationId);
        if (!prior.isEmpty()) return new Issued(prior.getFirst(), null, null);

        String id = UUID.randomUUID().toString();
        String number = "DEMO-" + UUID.randomUUID().toString().replace("-", "").substring(0,16).toUpperCase();
        String firstPin = Pins.temporary();
        db.update("""
            insert into demo_cards(card_id, application_id, card_number, card_type, limit_usd, document_number, pin_verifier)
            values (?,?,?,?,?,?,?)
            """, id, applicationId, number, request.cardType(), request.limitUsd(),
            request.documentNumber(), Pins.verifier(firstPin));
        return new Issued(id, number, firstPin);
    }

    public View view(String id) {
        return db.query("select card_number, pin_set from demo_cards where card_id=?", (row,n) -> {
            String number = row.getString(1);
            return new View(id, "•••• " + number.substring(number.length()-4), row.getBoolean(2));
        }, id).stream().findFirst().orElseThrow(() -> new Failure(404,"NOT_FOUND","Card unavailable."));
    }
}
