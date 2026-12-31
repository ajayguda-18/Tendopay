package com.samplebank.creditrating;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class RatingServiceTest {
    @Autowired RatingService service;
    @ParameterizedTest
    @CsvSource({"49999.99,0,50","50000,0,150","200000,1,150","200000.01,1,500","250000,2,300","0,3,300"})
    void boundaries(BigDecimal salary, int cards, int score) {
        assertEquals(score, RatingService.calculate(salary,cards));
    }
    @Test void savedScoreWins() {
        var first = service.assess("PASSPORT:DEMO-A1",new BigDecimal("75000"),0);
        var again = service.assess("PASSPORT:DEMO-A1",new BigDecimal("350000"),2);
        assertFalse(first.reusedScore());
        assertTrue(again.reusedScore());
        assertEquals(150,again.score());
        assertEquals(10000,again.limitUsd());
    }
    @Test void documentsHaveNoCard() {
        var result = RatingService.decide(50,false);
        assertNull(result.cardType());
        assertNull(result.limitUsd());
    }
    @Test void invalidInputsFail() {
        assertThrows(IllegalArgumentException.class, () -> RatingService.calculate(BigDecimal.TEN, -1));
        assertThrows(IllegalArgumentException.class, () -> RatingService.calculate(new BigDecimal("-1"), 1));
    }
}
