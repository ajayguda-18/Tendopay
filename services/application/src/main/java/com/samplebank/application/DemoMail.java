package com.samplebank.application;

import java.util.Map;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClientException;
import org.slf4j.LoggerFactory;

// Optional delivery simulation. The provider receives no personal or card data.
@Configuration
@EnableAsync
class DemoMail {
    @Async
    @TransactionalEventListener
    public void onDecision(ApplicationService.Decided event) {
        String key = System.getenv("RESEND_API_KEY");
        if (!"true".equals(System.getenv("BANK_TEST_EMAIL")) || key == null || key.isBlank()) return;
        try {
            ServiceClients.client("https://api.resend.com").post().uri("/emails")
                .headers(h -> h.setBearerAuth(key))
                .body(Map.of("from","Demo <onboarding@resend.dev>", "to",List.of("delivered@resend.dev"),
                             "subject","Sample card application", "text","Demo status: " + event.status()))
                .retrieve().toBodilessEntity();
        } catch (RestClientException ex) {
            LoggerFactory.getLogger(DemoMail.class).warn("Test notification unavailable. Application saved.");
        }
    }
}
