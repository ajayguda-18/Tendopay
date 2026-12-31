package com.samplebank.creditrating;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class RatingService {
    private final JdbcTemplate db;

    public RatingService(JdbcTemplate db) { this.db = db; }

    public record Decision(int score, String status, String cardType, Integer limitUsd, boolean reusedScore) {}

    // One local instance. The primary key also protects the database against duplicate scores.
    public synchronized Decision assess(String customerKey, BigDecimal salary, int cardCount) {
        if (salary.signum() < 0 || cardCount < 0) throw new IllegalArgumentException();
        var saved = db.queryForList("select score from credit_scores where customer_key = ?", Integer.class, customerKey);
        if (!saved.isEmpty()) return decide(saved.getFirst(), true);

        int score = calculate(salary, cardCount);
        db.update("insert into credit_scores(customer_key,score) values (?,?)", customerKey, score);
        return decide(score, false);
    }

    public static int calculate(BigDecimal salary, int cardCount) {
        if (salary.signum() < 0 || cardCount < 0) throw new IllegalArgumentException();
        if (cardCount >= 2) return 300;
        if (salary.compareTo(BigDecimal.valueOf(200000)) > 0) return 500;
        if (salary.compareTo(BigDecimal.valueOf(50000)) >= 0) return 150;
        return 50;
    }

    static Decision decide(int score, boolean reused) {
        return switch (score) {
            case 500 -> new Decision(score, "APPROVED", "PLATINUM", 40000, reused);
            case 300 -> new Decision(score, "APPROVED", "GOLD", 20000, reused);
            case 150 -> new Decision(score, "APPROVED", "VISA", 10000, reused);
            case 50  -> new Decision(score, "DOCUMENTS_REQUIRED", null, null, reused);
            default -> throw new Failure(422, "UNKNOWN_SCORE", "No decision rule exists for this score.");
        };
    }
}
