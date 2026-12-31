package com.samplebank.application;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
class ApplicationController {
    private final ApplicationService service;
    private final ServiceClients clients;

    ApplicationController(ApplicationService service, ServiceClients clients) {
        this.service = service;
        this.clients = clients;
    }
    private String owner(HttpSession session) {
        synchronized (session) {
            if (session.getAttribute("owner") == null)
                session.setAttribute("owner", UUID.randomUUID().toString());
            return (String) session.getAttribute("owner");
        }
    }
    @GetMapping("/health")
    Map<String,String> health() { return Map.of("status","UP","mode","SPRING_REST"); }

    @PostMapping("/api/applications")
    ResponseEntity<ApplicationService.Receipt> apply(@Valid @RequestBody ApplicationForm form, HttpSession session) {
        return ResponseEntity.accepted().cacheControl(CacheControl.noStore()).body(service.apply(form,owner(session)));
    }
    @GetMapping("/api/applications/{id}")
    ResponseEntity<ApplicationService.Status> status(@PathVariable UUID id, HttpSession session) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.status(id.toString(),owner(session)));
    }
    @GetMapping("/api/cards/{id}")
    ResponseEntity<ServiceClients.Masked> view(@PathVariable UUID id, HttpSession session) {
        service.verifyOwner(id.toString(),owner(session));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(clients.view(id.toString()));
    }
    public record PinForm(@NotBlank String cardNumber, @NotBlank String firstTimePin,
                          @NotBlank String documentNumber, @NotBlank String newPin, @NotBlank String confirmPin) {}

    @PostMapping("/api/pin/setup")
    Map<String,String> setup(@RequestHeader("X-Card-Id") UUID cardId,
                             @Valid @RequestBody PinForm form, HttpSession session) {
        service.verifyOwner(cardId.toString(),owner(session));
        clients.changePin(cardId.toString(),form);
        return Map.of("status","PIN_SET");
    }
}
