package com.samplebank.card;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class CardServiceTest {
    @Autowired CardService cards;
    @Autowired PinService pins;
    @Autowired JdbcTemplate db;
    private final String doc = "DEMO-123";
    private final CardService.Issue approval = new CardService.Issue(UUID.randomUUID(),"APPROVED","GOLD",20000,doc);

    @Test void pendingDocumentsCannotIssue() {
        var pending = new CardService.Issue(UUID.randomUUID(),"DOCUMENTS_REQUIRED",null,null,doc);
        assertEquals(422, assertThrows(Failure.class, () -> cards.issue(pending)).status);
    }
    @Test void duplicateDoesNotRevealSecrets() {
        var one = cards.issue(approval);
        var two = cards.issue(approval);
        assertEquals(one.cardId(), two.cardId());
        assertNull(two.firstTimePin());
        assertNull(two.cardNumber());
    }
    @Test void pinChangeIsAuditedExactlyOnce() {
        var card = cards.issue(approval);
        String id = card.cardId();
        String pin = card.firstTimePin();
        var wrong = new PinService.Setup(card.cardNumber(),"0000",doc,"0123","0123");
        var correct = new PinService.Setup(card.cardNumber(),pin,doc,"0123","0123");
        assertThrows(Failure.class, () -> pins.setup(id,wrong));
        assertFalse(cards.view(id).pinSetupComplete());
        pins.setup(id,correct);
        assertTrue(cards.view(id).pinSetupComplete());
        assertEquals(409, assertThrows(Failure.class, () -> pins.setup(id,correct)).status);
        assertEquals(1,db.queryForObject("select count(*) from pin_audits where card_id=?",Integer.class,id));
        String saved = db.queryForObject("select pin_verifier from demo_cards where card_id=?",String.class,id);
        assertFalse(Pins.matches(pin,saved));
        assertTrue(Pins.matches("0123",saved));
    }
}
