package com.samplebank.application;

import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ApplicationService {
    record Receipt(String applicationId, String status, ServiceClients.Issued demoCredentials) {}
    record Status(String applicationId, String status, int score, boolean reusedScore, String cardType, Integer limitUsd, String cardId) {}
    record Decided(String status) {}

    private final JdbcTemplate db;
    private final ServiceClients clients;
    private final ApplicationEventPublisher events;
    ApplicationService(JdbcTemplate db, ServiceClients clients, ApplicationEventPublisher events) {
        this.db = db;
        this.clients = clients;
        this.events = events;
    }

    @Transactional
    public Receipt apply(ApplicationForm form, String owner) {
        String id = UUID.randomUUID().toString();
        String key = form.customerKey();
        int updated = db.update("update applicants set full_name=?,email=? where customer_key=?",
                                form.fullName(),form.email(),key);
        if (updated == 0)
            db.update("insert into applicants(customer_key,full_name,email) values (?,?,?)",key,form.fullName(),form.email());

        var d = clients.rate(form);
        var card = switch (d.status()) {
            case "APPROVED" -> clients.issue(id,form,d);
            case "DOCUMENTS_REQUIRED" -> null;
            default -> throw new Failure(502,"INVALID_DECISION","The rating service returned an unknown decision.");
        };
        db.update("""
          insert into applications(application_id,owner_key,customer_key,employment_type,salary_usd,existing_cards,
          status,score,reused_score,card_type,limit_usd,card_id) values (?,?,?,?,?,?,?,?,?,?,?,?)
          """, id,owner,key,form.employmentType(),form.annualSalaryUsd(),form.existingCardCount(),
              d.status(),d.score(),d.reusedScore(),d.cardType(),d.limitUsd(),card == null ? null : card.cardId());
        events.publishEvent(new Decided(d.status()));
        // Synthetic first-time credentials are delivered once, only in the submitting browser's response.
        return new Receipt(id,"SUBMITTED",card);
    }

    Status status(String id, String owner) {
        return db.query("select * from applications where application_id=? and owner_key=?", (r,n) ->
            new Status(id,r.getString("status"),r.getInt("score"),r.getBoolean("reused_score"),
                       r.getString("card_type"),r.getObject("limit_usd",Integer.class),r.getString("card_id")),
            id,owner).stream().findFirst().orElseThrow(this::notFound);
    }
    void verifyOwner(String cardId, String owner) {
        if (!Boolean.TRUE.equals(db.queryForObject(
            "select exists(select 1 from applications where card_id=? and owner_key=?)",Boolean.class,cardId,owner)))
            throw notFound();
    }
    private Failure notFound() { return new Failure(404, "NOT_FOUND", "No matching record in this browser session."); }
}
