package com.paysmart.repository;

import com.paysmart.model.AaConsent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AaConsentRepository extends JpaRepository<AaConsent, UUID> {
    Optional<AaConsent> findByExternalConsentId(String externalConsentId);
    List<AaConsent> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
