package com.paysmart.repository;

import com.paysmart.model.LinkedBankAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LinkedBankAccountRepository extends JpaRepository<LinkedBankAccount, UUID> {
    List<LinkedBankAccount> findByUserIdOrderByPrimaryAccountDescCreatedAtAsc(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM LinkedBankAccount b WHERE b.id = :id")
    Optional<LinkedBankAccount> findByIdForUpdate(UUID id);
}
