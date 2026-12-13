package com.paysmart.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "linked_bank_accounts", schema = "public")
public class LinkedBankAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "consent_id")
    private UUID consentId;

    @Column(name = "fip_id", length = 64)
    private String fipId;

    @Column(name = "bank_name", nullable = false, length = 80)
    private String bankName;

    @Column(name = "short_code", nullable = false, length = 8)
    private String shortCode = "BK";

    @Column(name = "account_last4", nullable = false, length = 4)
    private String accountLast4;

    @Column(nullable = false, length = 11)
    private String ifsc;

    @Column(name = "account_type", nullable = false, length = 24)
    private String accountType = "Savings";

    @Column(name = "link_ref_number", length = 128)
    private String linkRefNumber;

    @Column(name = "balance_paise", nullable = false)
    private long balancePaise = 0L;

    @Column(name = "balance_synced_at")
    private OffsetDateTime balanceSyncedAt;

    @Column(name = "is_primary", nullable = false)
    private boolean primaryAccount = false;

    @Column(nullable = false, length = 24)
    private String source = "MANUAL";

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public UUID getConsentId() { return consentId; }
    public void setConsentId(UUID consentId) { this.consentId = consentId; }
    public String getFipId() { return fipId; }
    public void setFipId(String fipId) { this.fipId = fipId; }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public String getShortCode() { return shortCode; }
    public void setShortCode(String shortCode) { this.shortCode = shortCode; }
    public String getAccountLast4() { return accountLast4; }
    public void setAccountLast4(String accountLast4) { this.accountLast4 = accountLast4; }
    public String getIfsc() { return ifsc; }
    public void setIfsc(String ifsc) { this.ifsc = ifsc; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public String getLinkRefNumber() { return linkRefNumber; }
    public void setLinkRefNumber(String linkRefNumber) { this.linkRefNumber = linkRefNumber; }
    public long getBalancePaise() { return balancePaise; }
    public void setBalancePaise(long balancePaise) { this.balancePaise = balancePaise; }
    public OffsetDateTime getBalanceSyncedAt() { return balanceSyncedAt; }
    public void setBalanceSyncedAt(OffsetDateTime balanceSyncedAt) { this.balanceSyncedAt = balanceSyncedAt; }
    public boolean isPrimaryAccount() { return primaryAccount; }
    public void setPrimaryAccount(boolean primaryAccount) { this.primaryAccount = primaryAccount; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
