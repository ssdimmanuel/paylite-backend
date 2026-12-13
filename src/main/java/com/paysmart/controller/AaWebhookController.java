package com.paysmart.controller;

import com.paysmart.model.AaConsent;
import com.paysmart.repository.AaConsentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class AaWebhookController {

    private final AaConsentRepository consentRepository;

    public AaWebhookController(AaConsentRepository consentRepository) {
        this.consentRepository = consentRepository;
    }

    @GetMapping("/users/{userId}/aa/consents")
    public List<AaConsent> listConsents(@PathVariable UUID userId) {
        return consentRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @PostMapping("/webhooks/aa")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, Object> receiveAaWebhook(
            @RequestHeader(value = "x-jws-signature", required = false) String jwsSignature,
            @RequestBody Map<String, Object> payload
    ) {
        Object consentIdObj = payload.get("consentId");
        Object statusObj = payload.get("status");
        if (consentIdObj != null && statusObj != null) {
            consentRepository.findByExternalConsentId(consentIdObj.toString()).ifPresent(consent -> {
                consent.setStatus(statusObj.toString().toUpperCase());
                consent.setUpdatedAt(OffsetDateTime.now());
                consentRepository.save(consent);
            });
        }
        return Map.of(
                "received", true,
                "signaturePresent", jwsSignature != null && !jwsSignature.isBlank(),
                "timestamp", OffsetDateTime.now().toString()
        );
    }
}
