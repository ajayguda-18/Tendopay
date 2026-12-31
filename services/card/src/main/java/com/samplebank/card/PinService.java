package com.samplebank.card;

import java.util.UUID;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PinService {
    private final JdbcTemplate db;
    public PinService(JdbcTemplate db) { this.db = db; }

    public record Setup(@NotNull @Pattern(regexp="DEMO-[A-F0-9]{16}") String cardNumber,
                        @NotNull @Pattern(regexp="[0-9]{4}") String firstTimePin,
                        @NotNull @Pattern(regexp="DEMO-[A-Z0-9-]{2,32}") String documentNumber,
                        @NotNull @Pattern(regexp="[0-9]{4}") String newPin,
                        @NotNull @Pattern(regexp="[0-9]{4}") String confirmPin) {}
    private record Stored(String number, String document, String verifier, boolean complete, int failures) {}

    // Preserve failed-attempt counts. Database exceptions still roll back the change and audit together.
    @Transactional(noRollbackFor = Failure.class)
    public void setup(String cardId, Setup form) {
        if (!form.newPin().equals(form.confirmPin()) || form.newPin().equals(form.firstTimePin()))
            throw new Failure(400, "PIN_FORMAT", "Use a different four-digit PIN and confirm it.");
        Stored card = db.query("""
              select card_number,document_number,pin_verifier,pin_set,failures
              from demo_cards where card_id=? for update
              """, (row,n) -> new Stored(row.getString(1), row.getString(2), row.getString(3),
              row.getBoolean(4), row.getInt(5)), cardId).stream().findFirst()
              .orElseThrow(() -> new Failure(404, "NOT_FOUND", "Card unavailable."));
        if (card.complete()) throw new Failure(409, "PIN_ALREADY_SET", "PIN setup is already complete.");
        if (card.failures() >= 5) throw new Failure(429,"LOCKED","Too many attempts. Start a fresh demo application.");
        if (!card.number().equals(form.cardNumber()) || !card.document().equals(form.documentNumber())
            || !Pins.matches(form.firstTimePin(),card.verifier())) {
            db.update("update demo_cards set failures=failures+1 where card_id=?",cardId);
            throw new Failure(400, "INVALID_PIN_SETUP", "Check the card, document and first-time PIN.");
        }
        db.update("update demo_cards set pin_set=true,failures=0,pin_verifier=? where card_id=?",
                  Pins.verifier(form.newPin()),cardId);
        db.update("insert into pin_audits(audit_id,card_id,action_name) values (?,?,?)",
                  UUID.randomUUID().toString(),cardId,"FIRST_PIN_SET");
    }
}
