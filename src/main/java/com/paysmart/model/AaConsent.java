package com.paysmart.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "aa_consents", schema = "public")
public class AaConsent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 32)
    private String provider;

    @Column(name = "external_consent_id", nullable = false, unique = true, length = 128)
    private String externalConsentId;

    @Column(nullable = false, length = 128)
    private String vua;

    @Column(nullable = false, length = 24)
    private String status = "PENDING";

    @Column(name = "redirect_url")
    private String redirectUrl;

    @Column(name = "consent_start")
    private OffsetDateTime consentStart;

    @Column(name = "consent_expiry")
    private OffsetDateTime consentExpiry;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getExternalConsentId() { return externalConsentId; }
    public void setExternalConsentId(String externalConsentId) { this.externalConsentId = externalConsentId; }
    public String getVua() { return vua; }
    public void setVua(String vua) { this.vua = vua; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRedirectUrl() { return redirectUrl; }
    public void setRedirectUrl(String redirectUrl) { this.redirectUrl = redirectUrl; }
    public OffsetDateTime getConsentStart() { return consentStart; }
    public void setConsentStart(OffsetDateTime consentStart) { this.consentStart = consentStart; }
    public OffsetDateTime getConsentExpiry() { return consentExpiry; }
    public void setConsentExpiry(OffsetDateTime consentExpiry) { this.consentExpiry = consentExpiry; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
